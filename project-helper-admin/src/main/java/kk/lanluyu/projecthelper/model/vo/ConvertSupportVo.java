package kk.lanluyu.projecthelper.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 支持的文档转换类型
 *
 * @author zzh
 * @date 2026-08-28
 */
@Data
public class ConvertSupportVo {

    /**
     * 源类型标识：word/pdf/ppt/excel
     */
    private String source;

    /**
     * 源类型展示名称
     */
    private String label;

    /**
     * 可上传的文件后缀，如 ".doc,.docx,.xml"
     */
    private String extensions;

    /**
     * 可转换的目标类型：html/pdf/doc/docx
     */
    private List<String> targets;

    public ConvertSupportVo(String source, String label, String extensions, List<String> targets) {
        this.source = source;
        this.label = label;
        this.extensions = extensions;
        this.targets = targets;
    }
}
