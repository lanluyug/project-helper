package kk.lanluyu.projecthelper.core.util;

import kk.lanluyu.projecthelper.core.domain.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * EPUB电子书解析工具：EPUB本质是zip包，按container.xml找到OPF，
 * 再按OPF的spine阅读顺序抽取XHTML正文，内联CSS与图片（base64 data URI），
 * 合并为单个自包含HTML，供HTML输出或HTML转PDF使用
 *
 * @author zzh
 * @date 2026-08-28
 */
@Slf4j
public class EpubUtils {

    private EpubUtils() {}

    /**
     * 图片标签（img及svg的image，后者属性可能是xlink:href）
     */
    private static final Pattern IMG_TAG = Pattern.compile("(?is)<(img|image)\\b[^>]*>");
    /**
     * CSS中的 url(...) 引用
     */
    private static final Pattern CSS_URL = Pattern.compile("(?i)url\\(\\s*(['\"]?)([^'\")]+)\\1\\s*\\)");
    /**
     * link标签（从中提取样式表）
     */
    private static final Pattern LINK_TAG = Pattern.compile("(?is)<link\\b[^>]*>");
    private static final Pattern HREF_ATTR = Pattern.compile("(?i)href\\s*=\\s*([\"'])(.*?)\\1");
    private static final Pattern REL_ATTR = Pattern.compile("(?i)rel\\s*=\\s*([\"'])(.*?)\\1");
    private static final Pattern BODY_TAG = Pattern.compile("(?is)<body[^>]*>(.*?)</body>");
    /**
     * 章节间分页符，供HTML转PDF时换页
     */
    private static final String PAGE_BREAK = "<div style=\"page-break-after: always;\"></div>";

    /**
     * 将EPUB解包并合并为单个自包含HTML
     *
     * @param in EPUB文件流
     * @return 合并后的HTML文本（CSS与图片均已内联）
     */
    public static String toHtml(InputStream in) {
        Map<String, byte[]> entries = readEntries(in);
        String opfPath = findOpfPath(entries);
        byte[] opfBytes = entries.get(opfPath);
        if (opfBytes == null) {
            throw new CommonException("无效的EPUB文件：未找到OPF描述文件");
        }
        try {
            Document opf = parseXml(new ByteArrayInputStream(opfBytes));
            XPath xpath = XPathFactory.newInstance().newXPath();
            String opfDir = parentDir(opfPath);
            String title = xpath.evaluate(
                    "string(/*[local-name()='package']/*[local-name()='metadata']/*[local-name()='title'])", opf);
            if (!StringUtils.hasText(title)) {
                title = "EPUB";
            }

            // manifest：id -> href（相对OPF所在目录）
            Map<String, String> manifest = new HashMap<>();
            NodeList items = (NodeList) xpath.evaluate(
                    "//*[local-name()='manifest']/*[local-name()='item']", opf, XPathConstants.NODESET);
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                manifest.put(item.getAttribute("id"), item.getAttribute("href"));
            }
            // spine：阅读顺序
            List<String> spine = new ArrayList<>();
            NodeList refs = (NodeList) xpath.evaluate(
                    "//*[local-name()='spine']/*[local-name()='itemref']", opf, XPathConstants.NODESET);
            for (int i = 0; i < refs.getLength(); i++) {
                spine.add(manifest.get(((Element) refs.item(i)).getAttribute("idref")));
            }

            StringBuilder css = new StringBuilder();
            StringBuilder body = new StringBuilder();
            for (String href : spine) {
                if (href == null) {
                    continue;
                }
                String path = resolvePath(opfDir, href);
                byte[] docBytes = entries.get(path);
                if (docBytes == null) {
                    continue;
                }
                String doc = new String(docBytes, StandardCharsets.UTF_8);
                String baseDir = parentDir(path);
                css.append(extractCss(doc, baseDir, entries));
                String content = inlineImages(extractBody(doc), baseDir, entries);
                if (body.length() > 0) {
                    body.append('\n').append(PAGE_BREAK).append('\n');
                }
                body.append(content);
            }
            if (body.length() == 0) {
                throw new CommonException("EPUB中未找到可提取的正文内容");
            }
            return "<!DOCTYPE html>\n<html>\n<head>\n<meta charset=\"utf-8\"/>\n<title>" + escape(title)
                    + "</title>\n<style>\n" + css + "\n</style>\n</head>\n<body>\n" + body
                    + "\n</body>\n</html>";
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.error("EPUB解析失败", e);
            throw new CommonException("EPUB解析失败：" + e.getMessage());
        }
    }

    /**
     * 读取zip内全部文件条目，key为归一化后的路径
     */
    private static Map<String, byte[]> readEntries(InputStream in) {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zis = new ZipInputStream(in, StandardCharsets.UTF_8)) {
            ZipEntry entry;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                int n;
                while ((n = zis.read(buf)) != -1) {
                    bos.write(buf, 0, n);
                }
                entries.put(normalizePath(entry.getName()), bos.toByteArray());
                zis.closeEntry();
            }
        } catch (IOException e) {
            throw new CommonException("EPUB读取失败：" + e.getMessage());
        }
        if (entries.isEmpty()) {
            throw new CommonException("无效的EPUB文件：不是有效的zip结构");
        }
        return entries;
    }

    /**
     * 从container.xml中定位OPF路径
     */
    private static String findOpfPath(Map<String, byte[]> entries) {
        byte[] container = entries.get("META-INF/container.xml");
        if (container == null) {
            throw new CommonException("无效的EPUB文件：缺少META-INF/container.xml");
        }
        try {
            Document doc = parseXml(new ByteArrayInputStream(container));
            String path = XPathFactory.newInstance().newXPath().evaluate(
                    "string(/*[local-name()='container']/*[local-name()='rootfiles']"
                            + "/*[local-name()='rootfile'][1]/@full-path)", doc);
            if (!StringUtils.hasText(path)) {
                throw new CommonException("无效的EPUB文件：container.xml中缺少OPF路径");
            }
            return normalizePath(path);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            throw new CommonException("无效的EPUB文件：container.xml解析失败");
        }
    }

    /**
     * 抽取XHTML的body内容：优先DOM解析（可正确处理嵌套），失败则正则兜底
     */
    private static String extractBody(String doc) {
        try {
            Document d = parseXml(new ByteArrayInputStream(doc.getBytes(StandardCharsets.UTF_8)));
            NodeList bodies = d.getElementsByTagName("body");
            if (bodies.getLength() > 0) {
                Transformer transformer = TransformerFactory.newInstance().newTransformer();
                transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
                StringWriter sw = new StringWriter();
                transformer.transform(new DOMSource(bodies.item(0)), new StreamResult(sw));
                return sw.toString()
                        .replaceFirst("(?is)^<body[^>]*>", "")
                        .replaceFirst("(?is)</body>\\s*$", "");
            }
        } catch (Exception e) {
            // EPUB中XHTML不一定严格符合XML规范，走正则兜底
        }
        Matcher m = BODY_TAG.matcher(doc);
        return m.find() ? m.group(1) : doc;
    }

    /**
     * 收集文档引用的样式表内容，并内联样式表中url()引用的图片
     */
    private static String extractCss(String doc, String baseDir, Map<String, byte[]> entries) {
        StringBuilder css = new StringBuilder();
        Matcher m = LINK_TAG.matcher(doc);
        while (m.find()) {
            String tag = m.group();
            Matcher rel = REL_ATTR.matcher(tag);
            if (!rel.find() || !rel.group(2).toLowerCase().contains("stylesheet")) {
                continue;
            }
            Matcher href = HREF_ATTR.matcher(tag);
            if (!href.find()) {
                continue;
            }
            String cssPath = resolvePath(baseDir, href.group(2));
            byte[] cssBytes = entries.get(cssPath);
            if (cssBytes != null) {
                css.append(inlineCssUrls(new String(cssBytes, StandardCharsets.UTF_8),
                        parentDir(cssPath), entries)).append('\n');
            }
        }
        return css.toString();
    }

    /**
     * 将正文中的图片引用替换为base64 data URI
     */
    private static String inlineImages(String html, String baseDir, Map<String, byte[]> entries) {
        Matcher m = IMG_TAG.matcher(html);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String tag = m.group();
            tag = replaceAttr(tag, "src", baseDir, entries);
            tag = replaceAttr(tag, "xlink:href", baseDir, entries);
            tag = replaceAttr(tag, "href", baseDir, entries);
            m.appendReplacement(sb, Matcher.quoteReplacement(tag));
        }
        m.appendTail(sb);
        // style内联样式中的背景图等url()引用
        return inlineCssUrls(sb.toString(), baseDir, entries);
    }

    /**
     * 替换标签内指定属性值为data URI，未命中则原样返回
     */
    private static String replaceAttr(String tag, String attr, String baseDir, Map<String, byte[]> entries) {
        Matcher m = Pattern.compile("(?i)\\b" + Pattern.quote(attr) + "\\s*=\\s*([\"'])(.*?)\\1").matcher(tag);
        if (m.find()) {
            String dataUri = toDataUri(resolvePath(baseDir, m.group(2)), entries);
            if (dataUri != null) {
                return tag.substring(0, m.start(2)) + dataUri + tag.substring(m.end(2));
            }
        }
        return tag;
    }

    /**
     * 将CSS/url()中的资源引用替换为base64 data URI
     */
    private static String inlineCssUrls(String css, String baseDir, Map<String, byte[]> entries) {
        Matcher m = CSS_URL.matcher(css);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String dataUri = toDataUri(resolvePath(baseDir, m.group(2)), entries);
            m.appendReplacement(sb, Matcher.quoteReplacement(dataUri != null ? "url(" + dataUri + ")" : m.group()));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String toDataUri(String path, Map<String, byte[]> entries) {
        byte[] data = entries.get(path);
        if (data == null) {
            return null;
        }
        String mediaType = mediaType(path);
        return mediaType == null ? null : "data:" + mediaType + ";base64,"
                + Base64.getEncoder().encodeToString(data);
    }

    private static String mediaType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        if (lower.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".bmp")) {
            return "image/bmp";
        }
        return null;
    }

    /**
     * 以baseDir为基准解析相对路径（去掉锚点、处理../与./），返回归一化路径；
     * 外部链接与data URI原样返回（后续查找不会命中）
     */
    private static String resolvePath(String baseDir, String ref) {
        if (ref.startsWith("http") || ref.startsWith("data:") || ref.startsWith("#")) {
            return ref;
        }
        String path = ref;
        int sharp = path.indexOf('#');
        if (sharp >= 0) {
            path = path.substring(0, sharp);
        }
        if (path.startsWith("/")) {
            return normalizePath(path.substring(1));
        }
        return normalizePath(baseDir.isEmpty() ? path : baseDir + "/" + path);
    }

    private static String normalizePath(String path) {
        if (path.startsWith("./")) {
            path = path.substring(2);
        }
        Deque<String> stack = new ArrayDeque<>();
        for (String part : path.split("/")) {
            if (part.isEmpty() || ".".equals(part)) {
                continue;
            }
            if ("..".equals(part)) {
                if (!stack.isEmpty()) {
                    stack.pollLast();
                }
                continue;
            }
            stack.addLast(part);
        }
        return String.join("/", stack);
    }

    private static String parentDir(String path) {
        int slash = path.lastIndexOf('/');
        return slash < 0 ? "" : path.substring(0, slash);
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static Document parseXml(InputStream is) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // 不加载外部DTD（XHTML1.1文档常带DOCTYPE声明）
        try {
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        } catch (Exception ignore) {
            // 解析器不支持该特性时忽略
        }
        return factory.newDocumentBuilder().parse(is);
    }
}
