package kk.lanluyu.projecthelper.core.util;

import com.alibaba.excel.EasyExcelFactory;
import kk.lanluyu.projecthelper.core.domain.CommonException;
import kk.lanluyu.projecthelper.model.dto.ExportDto;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.text.StrUtil;
import org.dromara.hutool.core.util.CharsetUtil;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;


/**
 * @author zzh
 * @date 2024-04-30
 */
@Slf4j
public class ExportUtils {

    private ExportUtils(){}


    public static void setPdfResponse(HttpServletResponse response, String fileName) throws UnsupportedEncodingException {
        if(StrUtil.isEmpty(fileName)){
            fileName = "export.pdf";
        }
        response.setContentType("application/pdf");
        fileName = URLEncoder.encode(fileName, CharsetUtil.NAME_UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename="+fileName);

    }

    public static void setDocResponse(HttpServletResponse response, String fileName) throws UnsupportedEncodingException {
        if(StrUtil.isEmpty(fileName)){
            fileName = "export.doc";
        }
        response.setContentType("application/msword;charset=utf-8");
        fileName = URLEncoder.encode(fileName, CharsetUtil.NAME_UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename="+fileName);
    }

    public static void setExcelResponse(HttpServletResponse response, String fileName) throws UnsupportedEncodingException {
        if(StrUtil.isEmpty(fileName)){
            fileName = "export";
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(CharsetUtil.NAME_UTF_8);
        fileName = URLEncoder.encode(fileName, CharsetUtil.NAME_UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename="+fileName +".xlsx");
    }

    public static <T> void exportExcel(HttpServletResponse response, String fileName,
                                       Class<T> clazz, List<T> records){
        try{
            ExportUtils.setExcelResponse(response, fileName);
            EasyExcelFactory.write(response.getOutputStream(), clazz)
                    .autoCloseStream(Boolean.FALSE).sheet().doWrite(records);
        } catch (IOException e) {
            response.reset();
            response.setContentType("application/json");
            log.error("导出失败:{}", e.getMessage(), e);
            throw new CommonException("", "导出失败");
        }
    }

    public static void exportPdf(HttpServletResponse response, ExportDto exportDto){
        if(!exportDto.getFileName().endsWith(Html2PdfUtils.SUFFIX_PDF)){
            exportDto.setFileName( exportDto.getFileName() + Html2PdfUtils.SUFFIX_PDF);
        }
        try{
            ExportUtils.setPdfResponse(response, exportDto.getFileName());
            Html2PdfUtils.html2Pdf(exportDto.getText(), response);
        } catch (IOException e) {
            response.reset();
            response.setContentType("application/json");
            log.error("导出失败:{}", e.getMessage(), e);
            throw new CommonException("", "导出失败");
        }
    }

    public static void exportDoc(HttpServletResponse response, ExportDto exportDto){
        if(!exportDto.getFileName().endsWith(SUFFIX_DOC)){
            exportDto.setFileName( exportDto.getFileName() + SUFFIX_DOC);
        }
        try{
            ExportUtils.setDocResponse(response, exportDto.getFileName());
            response.getOutputStream().write(wrapWordHtml(exportDto.getText()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            response.getOutputStream().flush();
        } catch (IOException e) {
            response.reset();
            response.setContentType("application/json");
            log.error("导出失败:{}", e.getMessage(), e);
            throw new CommonException("", "导出失败");
        }
    }

    private static final String SUFFIX_DOC = ".doc";

    private static String wrapWordHtml(String html) {
        if(StrUtil.isEmpty(html)){
            html = "";
        }
        if(html.toLowerCase().contains("<html")){
            return html;
        }
        return "<html xmlns:o=\"urn:schemas-microsoft-com:office:office\""
                + " xmlns:w=\"urn:schemas-microsoft-com:office:word\""
                + " xmlns=\"http://www.w3.org/TR/REC-html40\">\n"
                + "<head><meta charset=\"utf-8\"/><title>export</title></head>\n"
                + "<body>\n" + html + "\n</body>\n</html>";
    }

}
