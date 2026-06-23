package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo2;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo3;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.io.file.FileUtil;
import org.dromara.hutool.core.text.StrUtil;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class InfoBreed3 {

    public static void readExcelDemo3(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Desktop\\demo123.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into MYSTEEL_XJXY.INFO_BREED_PART (COLUMN_ID, INFO_TYPE, CHANNEL_SORT, CHANNEL_NAME, PART_NAME, BREED_NAME)\n" +
                "values  ");
        String template = "('#{COLUMN_ID}',1, 0, '#{CHANNEL_NAME}', '#{PART_NAME}','#{BREED_NAME}'),\n";
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                String[] splits = demoData.getField3().split(";");
                for (String split : splits) {
                    String[] split1 = split.split(":");
                    String[] columnIds = split1[1].split(",");
                    for (String columnId : columnIds) {
                        String replace = template
                                .replace("#{COLUMN_ID}", columnId)
                                .replace("#{CHANNEL_NAME}", demoData.getField1())
                                .replace("#{PART_NAME}", split1[0])
                                .replace("#{BREED_NAME}", demoData.getField2())
                                ;

                        sb.append(replace);
                    }

                }

            }
        })).sheet().doRead();

//        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        log.info(sb.substring(0, sb.length() - 2) + ";");
    }

    public static void readExcelDemo4(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Desktop\\demo1234.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into MYSTEEL_XJXY.INFO_BREED_PART (COLUMN_ID, INFO_TYPE, CHANNEL_SORT, CHANNEL_NAME, PART_NAME, BREED_NAME)\n" +
                "values  ");
        String template = "('#{COLUMN_ID}',2, 0, '#{CHANNEL_NAME}', '#{PART_NAME}','#{BREED_NAME}'),\n";
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                if(StrUtil.isEmpty(demoData.getField3())){
                    continue;
                }
                String[] splits = demoData.getField3().split(";");
                for (String split : splits) {
                    String[] split1 = split.split(":");
                    String[] columnIds = split1[1].split(",");
                    for (String columnId : columnIds) {
                        String replace = template
                                .replace("#{COLUMN_ID}", columnId)
                                .replace("#{CHANNEL_NAME}", demoData.getField1())
                                .replace("#{PART_NAME}", split1[0])
                                .replace("#{BREED_NAME}", demoData.getField2())
                                ;

                        sb.append(replace);
                    }

                }

            }
        })).sheet().doRead();

//        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\fr_user.sql", StandardCharsets.UTF_8);
        log.info(sb.substring(0, sb.length() - 2) + ";");
    }

    public static void main(String[] args) {
        readExcelDemo4();
    }
}
