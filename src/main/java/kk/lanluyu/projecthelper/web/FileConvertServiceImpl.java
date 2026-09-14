package kk.lanluyu.projecthelper.web;

import cn.wisewe.docx4j.convert.builder.document.DocumentConvertType;
import cn.wisewe.docx4j.convert.builder.document.DocumentConverter;
import cn.wisewe.docx4j.convert.builder.portable.PortableConvertType;
import cn.wisewe.docx4j.convert.builder.portable.PortableConverter;
import cn.wisewe.docx4j.convert.builder.sheet.SpreadSheetConverter;
import cn.wisewe.docx4j.convert.builder.sheet.SpreadSheetOfficeConvertType;
import cn.wisewe.docx4j.convert.builder.slide.SlideConvertType;
import cn.wisewe.docx4j.convert.builder.slide.SlideConverter;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import kk.lanluyu.projecthelper.core.domain.CommonException;
import kk.lanluyu.projecthelper.core.util.EpubUtils;
import kk.lanluyu.projecthelper.core.util.Html2PdfUtils;
import kk.lanluyu.projecthelper.core.util.Pdf2EpubUtils;
import kk.lanluyu.projecthelper.model.vo.ConvertSupportVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zzh
 * @date 2026-08-28
 */
@Service
@Slf4j
public class FileConvertServiceImpl implements FileConvertService {

    private static final Map<String, ConvertSupportVo> SUPPORT = new LinkedHashMap<>();

    /**
     * 目标类型 -> ContentType
     */
    private static final Map<String, String> CONTENT_TYPES = new LinkedHashMap<>();

    /**
     * Markdown 解析器（线程安全，复用实例）
     */
    private static final Parser MD_PARSER = Parser.builder().build();
    private static final HtmlRenderer MD_RENDERER = HtmlRenderer.builder().build();

    static {
        SUPPORT.put("html", new ConvertSupportVo("html", "HTML文档", ".html,.htm",
                Arrays.asList("pdf", "doc", "epub")));
        SUPPORT.put("word", new ConvertSupportVo("word", "Word文档", ".doc,.docx,.xml",
                Arrays.asList("html", "pdf")));
        SUPPORT.put("pdf", new ConvertSupportVo("pdf", "PDF文档", ".pdf",
                Arrays.asList("html", "doc", "docx", "epub")));
        SUPPORT.put("ppt", new ConvertSupportVo("ppt", "PPT文档", ".ppt,.pptx",
                Arrays.asList("html", "pdf")));
        SUPPORT.put("excel", new ConvertSupportVo("excel", "Excel文档", ".xls,.xlsx,.xml",
                Collections.singletonList("html")));
        SUPPORT.put("epub", new ConvertSupportVo("epub", "EPUB电子书", ".epub",
                Arrays.asList("html", "pdf")));
        SUPPORT.put("md", new ConvertSupportVo("md", "Markdown文档", ".md",
                Arrays.asList("html", "pdf", "doc")));

        CONTENT_TYPES.put("html", "text/html;charset=utf-8");
        CONTENT_TYPES.put("pdf", "application/pdf");
        CONTENT_TYPES.put("doc", "application/msword");
        CONTENT_TYPES.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        CONTENT_TYPES.put("epub", "application/epub+zip");
        CONTENT_TYPES.put("md", "text/markdown;charset=utf-8");
    }

    @Override
    public List<ConvertSupportVo> support() {
        return SUPPORT.values().stream().collect(Collectors.toList());
    }

    @Override
    public void convert(MultipartFile file, String sourceType, String targetType, HttpServletResponse response) {
        if (!StringUtils.hasText(sourceType) || !SUPPORT.containsKey(sourceType)) {
            throw new CommonException("不支持的源文档类型：" + sourceType);
        }
        if (!StringUtils.hasText(targetType) || !SUPPORT.get(sourceType).getTargets().contains(targetType)) {
            throw new CommonException("不支持的转换：" + sourceType + " -> " + targetType);
        }
        if (file == null || file.isEmpty()) {
            throw new CommonException("请上传待转换的文件");
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (InputStream is = file.getInputStream()) {
            doConvert(is, bos, sourceType, targetType, file.getOriginalFilename());
        } catch (IOException e) {
            log.error("文件转换失败：{} -> {}", sourceType, targetType, e);
            throw new CommonException("文件转换失败：" + e.getMessage());
        }

        String fileName = buildFileName(file.getOriginalFilename(), targetType);
        response.setContentType(CONTENT_TYPES.get(targetType));
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName
                + ";filename*=UTF-8''" + fileName);
        try {
            response.getOutputStream().write(bos.toByteArray());
            response.getOutputStream().flush();
        } catch (IOException e) {
            log.error("转换结果写出失败", e);
            throw new CommonException("转换结果写出失败");
        }
    }

    /**
     * 按源/目标类型分派到 wisewe 转换器
     */
    private void doConvert(InputStream is, OutputStream os, String sourceType, String targetType, String originalFilename) {
        switch (sourceType) {
            case "html":
                String sourceHtml;
                try {
                    sourceHtml = readString(is);
                } catch (IOException e) {
                    log.error("读取HTML文件失败", e);
                    throw new CommonException("读取HTML文件失败");
                }
                switch (targetType) {
                    case "pdf":
                        writeHtmlPdf(sourceHtml, os);
                        break;
                    case "doc":
                        try {
                            os.write(wrapWordHtml(sourceHtml).getBytes(StandardCharsets.UTF_8));
                        } catch (IOException e) {
                            log.error("HTML转Word失败", e);
                            throw new CommonException("HTML转Word失败");
                        }
                        break;
                    case "epub":
                        writeHtmlEpub(sourceHtml, os, originalFilename);
                        break;
                    default:
                        throw new CommonException("不支持的转换：html -> " + targetType);
                }
                break;
            case "word":
                DocumentConverter.create()
                        .input(is)
                        .output(os)
                        .convert("pdf".equals(targetType) ? DocumentConvertType.PDF : DocumentConvertType.HTML);
                break;
            case "pdf":
                if ("epub".equals(targetType)) {
                    // wisewe不支持epub目标类型：用iText提取文本后自行打包EPUB
                    Pdf2EpubUtils.convert(is, os, originalFilename);
                } else {
                    PortableConverter.create()
                            .input(is)
                            .output(os)
                            .convert(PortableConvertType.valueOf(targetType.toUpperCase()));
                }
                break;
            case "ppt":
                SlideConverter.create()
                        .input(is)
                        .output(os)
                        .convert("pdf".equals(targetType) ? SlideConvertType.PDF : SlideConvertType.HTML);
                break;
            case "excel":
                SpreadSheetConverter.create()
                        .input(is)
                        .output(os)
                        .convert(SpreadSheetOfficeConvertType.HTML);
                break;
            case "epub":
                // wisewe不支持epub：先解包合并为自包含HTML，html直接输出，pdf复用HTML转PDF
                String html = EpubUtils.toHtml(is);
                if ("html".equals(targetType)) {
                    try {
                        os.write(html.getBytes(StandardCharsets.UTF_8));
                    } catch (IOException e) {
                        log.error("EPUB转HTML写出失败", e);
                        throw new CommonException("EPUB转HTML写出失败");
                    }
                } else {
                    String tempPath = Html2PdfUtils.html2Pdf(html, "");
                    try {
                        Files.copy(Paths.get(tempPath), os);
                    } catch (IOException e) {
                        log.error("EPUB转PDF失败", e);
                        throw new CommonException("EPUB转PDF失败");
                    } finally {
                        try {
                            Files.deleteIfExists(Paths.get(tempPath));
                        } catch (IOException ignore) {
                            // 临时文件删除失败不影响结果
                        }
                    }
                }
                break;
            case "md":
                // Markdown → HTML（用commonmark解析）
                String mdHtml;
                try {
                    Node document = MD_PARSER.parse(readString(is));
                    mdHtml = MD_RENDERER.render(document);
                } catch (IOException e) {
                    log.error("读取Markdown文件失败", e);
                    throw new CommonException("读取Markdown文件失败");
                }
                // 组装完整HTML骨架，带上通用样式
                mdHtml = buildMdHtml(mdHtml);
                switch (targetType) {
                    case "html":
                        try {
                            os.write(mdHtml.getBytes(StandardCharsets.UTF_8));
                        } catch (IOException e) {
                            log.error("Markdown转HTML写出失败", e);
                            throw new CommonException("Markdown转HTML写出失败");
                        }
                        break;
                    case "pdf":
                        String tempPath = Html2PdfUtils.html2Pdf(mdHtml, "");
                        try {
                            Files.copy(Paths.get(tempPath), os);
                        } catch (IOException e) {
                            log.error("Markdown转PDF失败", e);
                            throw new CommonException("Markdown转PDF失败");
                        } finally {
                            try {
                                Files.deleteIfExists(Paths.get(tempPath));
                            } catch (IOException ignore) {
                            }
                        }
                        break;
                    case "doc":
                        try {
                            os.write(wrapWordHtml(mdHtml).getBytes(StandardCharsets.UTF_8));
                        } catch (IOException e) {
                            log.error("Markdown转Word失败", e);
                            throw new CommonException("Markdown转Word失败");
                        }
                        break;
                    default:
                        throw new CommonException("不支持的转换：md -> " + targetType);
                }
                break;
            default:
                throw new CommonException("不支持的源文档类型：" + sourceType);
        }
    }

    /**
     * 读取InputStream为UTF-8字符串
     */
    private static String readString(InputStream is) throws IOException {
        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = is.read(b)) != -1) {
            buf.write(b, 0, n);
        }
        return buf.toString("UTF-8");
    }

    /**
     * 为Markdown转HTML/PDF/Word生成带样式的完整HTML文档
     */
    private static String buildMdHtml(String bodyHtml) {
        return "<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"utf-8\"/>\n<title>Markdown</title>\n"
            + "<style>\n"
            + "body { font-family: \"Microsoft YaHei\",\"PingFang SC\",Arial,sans-serif; line-height:1.8; color:#333; padding:24px; }\n"
            + "h1,h2,h3,h4 { margin:1.2em 0 0.6em; }\n"
            + "h1 { font-size:1.8em; border-bottom:2px solid #409eff; padding-bottom:8px; }\n"
            + "h2 { font-size:1.4em; border-bottom:1px solid #e8e8e8; padding-bottom:6px; }\n"
            + "p { margin:0.6em 0; }\n"
            + "pre { background:#f6f8fa; padding:12px; border-radius:6px; overflow-x:auto; }\n"
            + "code { background:#f6f8fa; padding:2px 4px; border-radius:3px; font-family:Consolas,\"Courier New\",monospace; }\n"
            + "pre code { background:none; padding:0; }\n"
            + "blockquote { border-left:4px solid #409eff; margin:0.8em 0; padding:4px 16px; color:#666; background:#f8f8f8; }\n"
            + "table { border-collapse:collapse; margin:0.8em 0; }\n"
            + "th,td { border:1px solid #ddd; padding:6px 12px; }\n"
            + "th { background:#f6f8fa; }\n"
            + "img { max-width:100%; }\n"
            + "a { color:#409eff; }\n"
            + "</style>\n</head>\n<body>\n" + bodyHtml + "\n</body>\n</html>";
    }

    /**
     * Word兼容HTML骨架，复用ExportUtils的相同逻辑
     */
    private static String wrapWordHtml(String html) {
        if (html.toLowerCase().contains("<html")) {
            return html;
        }
        return "<html xmlns:o=\"urn:schemas-microsoft-com:office:office\""
            + " xmlns:w=\"urn:schemas-microsoft-com:office:word\""
            + " xmlns=\"http://www.w3.org/TR/REC-html40\">\n"
            + "<head><meta charset=\"utf-8\"/><title>export</title></head>\n"
            + "<body>\n" + html + "\n</body>\n</html>";
    }

    private static void writeHtmlPdf(String html, OutputStream os) {
        String tempPath = Html2PdfUtils.html2Pdf(html, "");
        try {
            Files.copy(Paths.get(tempPath), os);
        } catch (IOException e) {
            log.error("HTML转PDF失败", e);
            throw new CommonException("HTML转PDF失败");
        } finally {
            try {
                Files.deleteIfExists(Paths.get(tempPath));
            } catch (IOException ignore) {
            }
        }
    }

    private static void writeHtmlEpub(String html, OutputStream os, String title) {
        String pdfPath = Html2PdfUtils.html2Pdf(html, "");
        try (InputStream pdfIn = Files.newInputStream(Paths.get(pdfPath))) {
            Pdf2EpubUtils.convert(pdfIn, os, title);
        } catch (IOException e) {
            log.error("HTML转EPUB失败", e);
            throw new CommonException("HTML转EPUB失败");
        } finally {
            try {
                Files.deleteIfExists(Paths.get(pdfPath));
            } catch (IOException ignore) {
            }
        }
    }

    /**
     * 保留原文件名（去后缀），替换为目标类型后缀，URL编码以支持中文文件名
     */
    private String buildFileName(String originalFilename, String targetType) {
        String baseName = StringUtils.hasText(originalFilename) ? originalFilename : "converted";
        int dot = baseName.lastIndexOf('.');
        if (dot > 0) {
            baseName = baseName.substring(0, dot);
        }
        try {
            return URLEncoder.encode(baseName + "." + targetType, "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            return "converted." + targetType;
        }
    }
}
