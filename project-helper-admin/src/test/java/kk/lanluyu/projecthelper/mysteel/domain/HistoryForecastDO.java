package kk.lanluyu.projecthelper.mysteel.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import lombok.Data;

import java.util.Date;

@Data
public class HistoryForecastDO {

    @ExcelProperty("日期")
    @DateTimeFormat("yyyy-MM-dd")
    private Date date;

    @ExcelProperty(value = "本期预测")
    @NumberFormat("#.##%")
    private Double thisValue;
    @ExcelProperty(value = "实际均价")
    @NumberFormat("#.##%")
    private Double actualAvgValue;
    @ExcelProperty(value = "准确/不准确")
    private String accuracy;
    @ExcelProperty(value = "累计准确率")
    private String thisCumulativeAccuracyRate;


    @ExcelProperty(value = "第二期预测")
    @NumberFormat("#.##%")
    private Double secondValue;
    @ExcelProperty(value = "第二期实际均价")
    @NumberFormat("#.##%")
    private Double secondActualAvgValue;
    @ExcelProperty(value = "准确/不准确")
    private String secondAccuracy;
    @ExcelProperty(value = "累计准确率")
    private String secondCumulativeAccuracyRate;


    @ExcelProperty(value = "第三期预测")
    @NumberFormat("#.##%")
    private Double thirdValue;
    @ExcelProperty(value = "第三期实际均价")
    @NumberFormat("#.##%")
    private Double thirdActualAvgValue;
    @ExcelProperty(value = "准确/不准确")
    private String thirdAccuracy;
    @ExcelProperty(value = "累计准确率")
    private String thirdCumulativeAccuracyRate;


    @ExcelProperty(value = "第四期预测")
    @NumberFormat("#.##%")
    private Double fourthValue;
    @ExcelProperty(value = "第四期实际均价")
    @NumberFormat("#.##%")
    private Double fourthActualAvgValue;
    @ExcelProperty(value = "准确/不准确")
    private String fourthAccuracy;
    @ExcelProperty(value = "累计准确率")
    private String fourthCumulativeAccuracyRate;

}
