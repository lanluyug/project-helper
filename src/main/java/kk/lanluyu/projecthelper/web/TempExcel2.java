package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo2;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo3;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.io.file.FileUtil;
import org.dromara.hutool.core.text.StrUtil;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class TempExcel2 {

    public static void readExcelDemo3(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Desktop\\demo1.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into fr_config (module_name, field, field_value, comment, is_delete)\n" +
                "values ");
        String template = "('黑色品种单位成本','#{field}','#{field_value}', '', 0),\n";
        AtomicInteger id = new AtomicInteger(1500);
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                String replace = template
                        .replace("#{field_value}", "$" + demoData.getField1() + " * $" + demoData.getField2())
                        .replace("#{field}", demoData.getField3());
                sb.append(replace);
            }
        })).sheet().doRead();

//        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        log.info(sb.substring(0, sb.length() - 2) + ";");
    }


    public static void readExcelDemo4(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Desktop\\demo4.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder();
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                String replace = "$" + demoData.getField1() + " + ";
                sb.append(replace);
            }
        })).sheet().doRead();

//        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        log.info(sb.substring(0, sb.length() - 2) + ";");
    }
    public static void readExcelDemo1(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "E:\\桌面20250807\\fsdownload\\厦门国贸\\资讯中心新增主站品种数据.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into mysteel_hygg.fr_user (id, user_name, account_name, password, user_type, telephone, mail, locale, department_name, department_id, company_id, company_name, is_enable, is_delete, creator_id, creator_name, update_id, update_name, create_time, update_time, position, account_type, dead_line, employee_id, company_type, has_upload_permission, firm_name)\n" +
                "values");
        String template = "(#{id}, '#{userName}', '#{accountName}', 'q6fgd_8Ruct98rT0zThtFQ', 0, '15898969851', '', 1, '#{departmentName}', null, 1, '衡阳钢管', 1, 1, 1, '超级管理员', 1, '超级管理员', '2025-09-15 09:25:05', '2025-09-15 09:25:05', '', 0, null, #{employeeId}, 0, 0, '#{firmName}'),\n";
        AtomicInteger id = new AtomicInteger(1500);
        EasyExcel.read(fileName, ExcelDemo2.class, new PageReadListener<ExcelDemo2>(dataList -> {
            for (ExcelDemo2 demoData : dataList) {
                if(StrUtil.isEmpty(demoData.getAccountName())){
                    continue;
                }
                String replace = template
                        .replace("#{id}", id.getAndIncrement() + "")
                        .replace("#{userName}", demoData.getUserName())
                        .replace("#{accountName}", demoData.getAccountName())
                        .replace("#{departmentName}", demoData.getDepartmentName())
                        .replace("#{employeeId}", demoData.getEmployeeId())
                        .replace("#{firmName}", demoData.getFirmName());
                sb.append(replace);
            }
        })).sheet().doRead();

        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        //log.info(sb.substring(0, sb.length() - 2) + ";");
    }

    public static void main(String[] args) {
        readExcelDemo4();
    }
}
