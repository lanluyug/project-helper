package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import kk.lanluyu.projecthelper.model.temp.EnterpriseData;
import kk.lanluyu.projecthelper.model.temp.ExcelListener;
import org.dromara.hutool.core.data.id.IdUtil;
import org.dromara.hutool.core.date.DateUtil;

import java.util.List;

public class ExcelToSqlGenerator {

    public static void main(String[] args) {
        // Excel 文件路径（放在项目根目录）
        String filePath = "C:\\Users\\pc\\xwechat_files\\zongzhihui832496_8638\\msg\\file\\2026-06\\新建 Microsoft Excel 工作表 (3).xlsx";

        // 1. 读取 Excel
        ExcelListener listener = new ExcelListener();
        EasyExcel.read(filePath, EnterpriseData.class, listener)
                .sheet()
                .doRead();

        // 2. 获取数据
        List<EnterpriseData> dataList = listener.getDataList();

        // 3. 生成并打印 SQL
        generateSql(dataList);
    }

    /**
     * 生成 INSERT SQL
     */
    private static void generateSql(List<EnterpriseData> dataList) {
        String sqlTemplate = "INSERT into database_enterprise_data (index_code, data_date, data_value, publish_time, update_time, is_delete, ms_id) values ('%s','%s','%s','%s','%s',%s,'%s');";

        for (EnterpriseData data : dataList) {
            String sql = String.format(sqlTemplate,
                    "1f75d89d-eb72-4682-abbb-a661173d5edf",
                    DateUtil.formatDate(DateUtil.parse(data.getDataDate())),
                    data.getDataValue(),
                    DateUtil.now(),
                    DateUtil.now(),
                    0,
                    IdUtil.fastUUID());

            // 打印 SQL（可直接复制到数据库执行）
            System.out.println(sql);
        }
    }
}