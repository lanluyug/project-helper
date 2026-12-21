package kk.lanluyu.projecthelper.model.dos;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class IndexCodeData {
    // 读取第一列，索引为0
    @ExcelProperty(index = 0)
    private String indexCode;
}