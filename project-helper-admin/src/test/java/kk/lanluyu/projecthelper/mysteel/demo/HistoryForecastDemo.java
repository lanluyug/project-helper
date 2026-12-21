package kk.lanluyu.projecthelper.mysteel.demo;

import com.alibaba.excel.EasyExcel;
import com.github.jsonzou.jmockdata.JMockData;
import kk.lanluyu.projecthelper.mysteel.domain.HistoryForecastDO;
import kk.lanluyu.projecthelper.mysteel.domain.MergeFirstRowStrategy;
import org.dromara.hutool.core.collection.ListUtil;
import org.dromara.hutool.core.io.file.FileUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class HistoryForecastDemo {


    private static final File file = FileUtil.touch("C:\\Users\\pc\\Downloads\\simple07.xlsx");

    public static void main(String[] args) {

        List<HistoryForecastDO> datas = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            HistoryForecastDO historyForecastDO = JMockData.mock(HistoryForecastDO.class);
            datas.add(historyForecastDO);
        }

        List<List<String>> heads = buildMonthHead();
        EasyExcel.write(file, HistoryForecastDO.class)
                .sheet()
                .head(heads)
                .registerWriteHandler(new MergeFirstRowStrategy()) // 合并策略
                .doWrite(datas);
    }

    private static List<List<String>> buildMonthHead(){
        return ListUtil.of(ListUtil.of("模型准确率说明：预测涨跌与实际涨跌方向相同时或者预测涨跌与实际方向相反，但是误差不超过千分之五时，判断为预测正确\n" +
                        "预测更新日期：模型更新日期\n" +
                        "实际价格：预测标的的实际周均价\n" +
                        "累计准确率：以所导出的第一条预测更新日期数据为起点，滚动至相应日期计算累计准确率", "预测更新日期"),
                ListUtil.of("", "本月预测"), ListUtil.of("", "实际均价"),
                ListUtil.of("", "准确/不准确"), ListUtil.of("", "累计准确率"),
                ListUtil.of("", "第二月预测"), ListUtil.of("", "实际均价"),
                ListUtil.of("", "准确/不准确"), ListUtil.of("", "累计准确率"),
                ListUtil.of("", "第三月预测"), ListUtil.of("", "实际均价"),
                ListUtil.of("", "准确/不准确"), ListUtil.of("", "累计准确率"),
                ListUtil.of("", "第四月预测"), ListUtil.of("", "实际均价"),
                ListUtil.of("", "准确/不准确"), ListUtil.of("", "累计准确率")
        );
    }

}
