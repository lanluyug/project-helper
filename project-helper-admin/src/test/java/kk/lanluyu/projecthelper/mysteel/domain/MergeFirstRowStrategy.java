package kk.lanluyu.projecthelper.mysteel.domain;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.FontProperty;
import com.alibaba.excel.metadata.property.StyleProperty;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

public class MergeFirstRowStrategy implements CellWriteHandler {


    // 合并单元格
    @Override
    public void afterCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
        if (relativeRowIndex != null && relativeRowIndex == 0) {
            Sheet sheet = writeSheetHolder.getSheet();
            // 合并第一行的第0列到第2列（索引从0开始）
            sheet.addMergedRegionUnsafe(new CellRangeAddress(0, 0, 0, 16));
            sheet.getRow(0).setHeight((short) 1511);
            if(head != null){
                FontProperty fontProperty = new FontProperty();
                fontProperty.setBold(false);
                head.setHeadFontProperty(fontProperty);

                StyleProperty styleProperty = new StyleProperty();
                styleProperty.setHorizontalAlignment(HorizontalAlignment.LEFT);
                styleProperty.setShrinkToFit(true);

                head.setHeadStyleProperty(styleProperty);
            }
        }

    }

    @Override
    public void afterCellDispose(CellWriteHandlerContext context) {
        Sheet sheet = context.getWriteSheetHolder().getSheet();
        int columnIndex = context.getColumnIndex();
        // 单位转换：字符数*256
        if(columnIndex == 0){
            sheet.setColumnWidth(columnIndex, 16 * 256);
        }else{
            sheet.setColumnWidth(columnIndex, 15 * 256);
        }
    }
}