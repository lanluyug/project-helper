package kk.lanluyu.projecthelper.core.util;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.canvas.parser.PdfCanvasProcessor;
import com.itextpdf.kernel.pdf.canvas.parser.listener.LocationTextExtractionStrategy;
import kk.lanluyu.projecthelper.core.domain.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * PDF转EPUB工具：用iText逐页提取文本，按页生成XHTML章节，
 * 打包为EPUB 2.0结构（mimetype必须是首个且不压缩的zip条目）
 *
 * @author zzh
 * @date 2026-08-28
 */
@Slf4j
public class Pdf2EpubUtils {

    private Pdf2EpubUtils() {}

    /**
     * 段落结束标点：行尾命中则该行视为段落结尾，下一行另起段落
     */
    private static final String PARAGRAPH_END = "。！？!?；;";

    private static final String CONTAINER_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
            + "<container version=\"1.0\" xmlns=\"urn:oasis:names:tc:opendocument:xmlns:container\">\n"
            + "  <rootfiles>\n"
            + "    <rootfile full-path=\"OEBPS/content.opf\" media-type=\"application/oebps-package+xml\"/>\n"
            + "  </rootfiles>\n"
            + "</container>\n";

    private static final String CSS = "body { line-height: 1.8; }\n"
            + "h2.page { font-size: 0.8em; font-weight: normal; color: #999; text-align: right; }\n";

    /**
     * PDF转EPUB，结果写入输出流
     *
     * @param is     PDF文件流
     * @param os     EPUB输出流
     * @param title  书名（一般取原PDF文件名，可为空）
     */
    public static void convert(InputStream is, OutputStream os, String title) {
        List<String> pages = extractPages(is);
        if (!StringUtils.hasText(title)) {
            title = "PDF转换文档";
        }
        int dot = title.lastIndexOf('.');
        if (dot > 0) {
            title = title.substring(0, dot);
        }
        String uuid = UUID.randomUUID().toString();
        try (ZipOutputStream zos = new ZipOutputStream(os, StandardCharsets.UTF_8)) {
            writeMimetype(zos);
            writeEntry(zos, "META-INF/container.xml", CONTAINER_XML);
            writeEntry(zos, "OEBPS/style.css", CSS);

            StringBuilder manifest = new StringBuilder("    <item id=\"css\" href=\"style.css\" media-type=\"text/css\"/>\n");
            StringBuilder spine = new StringBuilder();
            for (int i = 1; i <= pages.size(); i++) {
                String id = "page" + i;
                manifest.append("    <item id=\"").append(id).append("\" href=\"text/page").append(i)
                        .append(".xhtml\" media-type=\"application/xhtml+xml\"/>\n");
                spine.append("    <itemref idref=\"").append(id).append("\"/>\n");
                writeEntry(zos, "OEBPS/text/page" + i + ".xhtml",
                        pageXhtml(i, toParagraphs(pages.get(i - 1))));
            }
            writeEntry(zos, "OEBPS/content.opf", buildOpf(title, uuid, manifest, spine));
        } catch (IOException e) {
            log.error("EPUB打包失败", e);
            throw new CommonException("EPUB打包失败：" + e.getMessage());
        }
    }

    /**
     * 逐页提取PDF文本
     */
    private static List<String> extractPages(InputStream is) {
        PdfDocument pdf = null;
        try {
            pdf = new PdfDocument(new PdfReader(is));
            int count = pdf.getNumberOfPages();
            List<String> pages = new ArrayList<>(count);
            for (int i = 1; i <= count; i++) {
                LocationTextExtractionStrategy strategy = new LocationTextExtractionStrategy();
                new PdfCanvasProcessor(strategy).processPageContent(pdf.getPage(i));
                pages.add(strategy.getResultantText());
            }
            return pages;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("PDF解析失败", e);
            throw new CommonException("PDF解析失败：" + e.getMessage());
        } finally {
            if (pdf != null) {
                pdf.close();
            }
        }
    }

    /**
     * 把按行输出的页面文本合并为段落：空行分段；行尾为句末标点时分段；
     * 相邻两行仅在均为西文时补空格拼接
     */
    private static List<String> toParagraphs(String pageText) {
        List<String> paragraphs = new ArrayList<>();
        if (!StringUtils.hasText(pageText)) {
            return paragraphs;
        }
        StringBuilder cur = new StringBuilder();
        for (String raw : pageText.split("\r?\n")) {
            String line = raw.trim();
            if (line.isEmpty()) {
                flush(paragraphs, cur);
                continue;
            }
            if (cur.length() > 0 && needSpace(cur.charAt(cur.length() - 1), line.charAt(0))) {
                cur.append(' ');
            }
            cur.append(line);
            if (PARAGRAPH_END.indexOf(line.charAt(line.length() - 1)) >= 0) {
                flush(paragraphs, cur);
            }
        }
        flush(paragraphs, cur);
        return paragraphs;
    }

    private static void flush(List<String> paragraphs, StringBuilder cur) {
        if (cur.length() > 0) {
            paragraphs.add(cur.toString());
            cur.setLength(0);
        }
    }

    private static boolean needSpace(char left, char right) {
        return isAsciiWord(left) && isAsciiWord(right);
    }

    private static boolean isAsciiWord(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    private static String pageXhtml(int pageNo, List<String> paragraphs) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
          .append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.1//EN\" \"http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd\">\n")
          .append("<html xmlns=\"http://www.w3.org/1999/xhtml\">\n<head>\n<title>第").append(pageNo).append("页</title>\n")
          .append("<link rel=\"stylesheet\" type=\"text/css\" href=\"../style.css\"/>\n</head>\n<body>\n")
          .append("<h2 class=\"page\">第 ").append(pageNo).append(" 页</h2>\n");
        if (paragraphs.isEmpty()) {
            sb.append("<p>［本页无可提取的文本，可能为图片页］</p>\n");
        } else {
            for (String p : paragraphs) {
                sb.append("<p>").append(escape(p)).append("</p>\n");
            }
        }
        return sb.append("</body>\n</html>\n").toString();
    }

    private static String buildOpf(String title, String uuid, StringBuilder manifest, StringBuilder spine) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<package xmlns=\"http://www.idpf.org/2007/opf\" version=\"2.0\" unique-identifier=\"uid\">\n"
                + "  <metadata xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:opf=\"http://www.idpf.org/2007/opf\">\n"
                + "    <dc:title>" + escape(title) + "</dc:title>\n"
                + "    <dc:language>zh</dc:language>\n"
                + "    <dc:identifier id=\"uid\" opf:scheme=\"UUID\">" + uuid + "</dc:identifier>\n"
                + "  </metadata>\n"
                + "  <manifest>\n" + manifest + "  </manifest>\n"
                + "  <spine>\n" + spine + "  </spine>\n"
                + "</package>\n";
    }

    /**
     * mimetype条目须 STORED（不压缩）且为zip首个条目，否则部分阅读器不识别
     */
    private static void writeMimetype(ZipOutputStream zos) throws IOException {
        byte[] mime = "application/epub+zip".getBytes(StandardCharsets.US_ASCII);
        ZipEntry entry = new ZipEntry("mimetype");
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(mime.length);
        entry.setCompressedSize(mime.length);
        CRC32 crc = new CRC32();
        crc.update(mime);
        entry.setCrc(crc.getValue());
        zos.putNextEntry(entry);
        zos.write(mime);
        zos.closeEntry();
    }

    private static void writeEntry(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
