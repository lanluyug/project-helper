package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo3;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.text.StrUtil;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class CompanyBreed4 {

    public static void readExcelDemo3(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Documents\\WPS Cloud Files\\.248342109\\cachedata\\8F7AD57FE1CB49BE93B2CC5E51449810\\近4年数据集合.xls";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into mysteel_hygg.database_index_lt_company_map (breed, company, nick_name, data_date)\n" +
                "values  ");
        String template = "('#{breed}', '#{company}', '#{nick_name}', '2025-12-10 15:40:00'),\n";
        List<ExcelDemo3> list = new ArrayList<>();
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(list::addAll)).sheet().doRead();
        Map<String, List<ExcelDemo3>> collect = list.stream().collect(Collectors.groupingBy(ExcelDemo3::getField1));
        collect.forEach((key, list1) -> {
            Set<String> companySet = list1.stream()
                    .map(ExcelDemo3::getField3)
                    .collect(Collectors.toSet());
            int i = 1;
            for (String company : companySet) {
                if("null".equals( company)){
                    continue;
                }
                String replace = template
                        .replace("#{breed}", key)
                        .replace("#{company}", company)
                        .replace("#{nick_name}", "供应商" + i)
                        ;
                i++;
                sb.append(replace);
            }
        });

//        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        log.info(sb.substring(0, sb.length() - 2) + ";");
    }
    public static void main(String[] args) {
        readExcelDemo3();
    }
}
