package kk.lanluyu.projecthelper.model.temp;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import java.util.ArrayList;
import java.util.List;

public class ExcelListener extends AnalysisEventListener<EnterpriseData> {

    // 存放读取到的数据
    private final List<EnterpriseData> dataList = new ArrayList<>();

    // 读取一行数据
    @Override
    public void invoke(EnterpriseData data, AnalysisContext context) {
        dataList.add(data);
    }

    // 读取完毕
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        System.out.println("✅ Excel 读取完成，共 " + dataList.size() + " 条数据");
    }

    // 获取数据
    public List<EnterpriseData> getDataList() {
        return dataList;
    }
}