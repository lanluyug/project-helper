package kk.lanluyu.projecthelper.web;

import kk.lanluyu.projecthelper.model.vo.ConvertSupportVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 文档转换服务，基于 cn.wisewe docx4j-wisewe-convert
 *
 * @author zzh
 * @date 2026-08-28
 */
public interface FileConvertService {

    /**
     * 支持的转换类型清单
     *
     * @return {@link List}<{@link ConvertSupportVo}>
     */
    List<ConvertSupportVo> support();

    /**
     * 文档转换并写入响应流
     *
     * @param file       上传的源文件
     * @param sourceType 源类型：html/word/pdf/ppt/excel/epub
     * @param targetType 目标类型：html/pdf/doc/docx/epub
     * @param response   响应
     */
    void convert(MultipartFile file, String sourceType, String targetType, HttpServletResponse response);
}
