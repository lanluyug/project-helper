package kk.lanluyu.projecthelper.model.temp;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class EnterpriseData {

    @ExcelProperty(index = 0, value = "index_code")
    private String indexCode;

    @ExcelProperty(index = 1, value = "data_date")
    private String dataDate;

    @ExcelProperty(index = 2, value = "data_value")
    private String dataValue;

    @ExcelProperty(index = 3, value = "publish_time")
    private String publishTime;

    @ExcelProperty(index = 4, value = "update_time")
    private String updateTime;

    @ExcelProperty(index = 5, value = "is_delete")
    private Integer isDelete;

    @ExcelProperty(index = 6, value = "ms_id")
    private String msId;

    @ExcelProperty(index = 7, value = "remark")
    private String remark;
}