package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import com.alibaba.fastjson2.JSON;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo3;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.io.file.FileUtil;
import org.dromara.hutool.core.text.StrUtil;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class InfoTagExcel {


    public static void readExcelDemo2(){

//        String sheetName = "有色金属";
//        AtomicInteger id = new AtomicInteger(2500);
//
        String sheetName = "农产品";
        AtomicInteger id = new AtomicInteger(3500);


        String sqlFileName = "info_tag_" + sheetName + ".sql";
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "E:\\桌面20250807\\fsdownload\\厦门国贸\\资讯中心新增主站品种数据.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into info_breed_tag (id,breed_id, pid, level, tag_name_path, tag_name, tag_sort, channel_name)\n" +
                "values");
        String template = "(#{id},'#{breed_id}',#{pid}, #{level}, '#{tag_name_path}', '#{tag_name}', #{tag_sort}, '#{channel_name}'),\n";


        ArrayList<ExcelDemo3> list = new ArrayList<>();
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                if("全部".equals(demoData.getField1()) || StrUtil.isEmpty(demoData.getField1())){
                    continue;
                }
                list.add(demoData);

            }
        })).sheet(sheetName).doRead();

        List<ExcelDemo3> level1 = list.stream()
                .filter(d -> Objects.equals("1", d.getField2()))
                .collect(Collectors.toList());
        Map<String, String> map = new HashMap<>();
        int sort1 = 0;
        for (ExcelDemo3 demoData : level1) {
            String idgStr = id.getAndIncrement() + "";
            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", "0")
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }
        List<ExcelDemo3> level2 = list.stream()
                .filter(d -> Objects.equals("2", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level2) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            try{
                String replace = template
                        .replace("#{id}",  idgStr)
                        .replace("#{breed_id}", demoData.getField3())
                        .replace("#{pid}", map.get(items[1]))
                        .replace("#{level}", demoData.getField2())
                        .replace("#{tag_name_path}", demoData.getField5())
                        .replace("#{tag_name}", demoData.getField4())
                        .replace("#{tag_sort}", ++sort1 + "")
                        .replace("#{channel_name}", sheetName)
                        ;
                sb.append(replace);
            }catch (Exception e){
                log.error(JSON.toJSONString(demoData));
            }
        }
        List<ExcelDemo3> level3 = list.stream()
                .filter(d -> Objects.equals("3", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level3) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", map.get(items[2]))
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }


        List<ExcelDemo3> level4 = list.stream()
                .filter(d -> Objects.equals("4", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level4) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", map.get(items[3]))
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }


        List<ExcelDemo3> level5 = list.stream()
                .filter(d -> Objects.equals("5", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level5) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            try{
                String replace = template
                        .replace("#{id}",  idgStr)
                        .replace("#{breed_id}", demoData.getField3())
                        .replace("#{pid}", map.get(items[4]))
                        .replace("#{level}", demoData.getField2())
                        .replace("#{tag_name_path}", demoData.getField5())
                        .replace("#{tag_name}", demoData.getField4())
                        .replace("#{tag_sort}", ++sort1 + "")
                        .replace("#{channel_name}", sheetName)
                        ;
                sb.append(replace);
            }catch (Exception e){
                log.error(JSON.toJSONString(demoData));
            }
        }
        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\" + sqlFileName, StandardCharsets.UTF_8);
        //log.info(sb.substring(0, sb.length() - 2) + ";");
    }

    public static void readExcelDemo1(){
//        String sheetName = "能源化工";
//        AtomicInteger id = new AtomicInteger(1500);
//
//        String sheetName = "新能源新材料";
//        AtomicInteger id = new AtomicInteger(4500);

        String sheetName = "建筑材料";
        AtomicInteger id = new AtomicInteger(5500);

        String sqlFileName = "info_tag_" + sheetName + ".sql";
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "E:\\桌面20250807\\fsdownload\\厦门国贸\\资讯中心新增主站品种数据.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        StringBuilder sb = new StringBuilder("insert into info_breed_tag (id,breed_id, pid, level, tag_name_path, tag_name, tag_sort, channel_name)\n" +
                "values");
        String template = "(#{id},'#{breed_id}',#{pid}, #{level}, '#{tag_name_path}', '#{tag_name}', #{tag_sort}, '#{channel_name}'),\n";

        ArrayList<ExcelDemo3> list = new ArrayList<>();
        EasyExcel.read(fileName, ExcelDemo3.class, new PageReadListener<ExcelDemo3>(dataList -> {
            for (ExcelDemo3 demoData : dataList) {
                if("全部".equals(demoData.getField1()) || StrUtil.isEmpty(demoData.getField1())){
                    continue;
                }
                list.add(demoData);

            }
        })).sheet(sheetName).doRead();

        List<ExcelDemo3> level1 = list.stream()
                .filter(d -> Objects.equals("1", d.getField2()))
                .collect(Collectors.toList());
        Map<String, String> map = new HashMap<>();
        int sort1 = 0;
        for (ExcelDemo3 demoData : level1) {
            String idgStr = id.getAndIncrement() + "";
            map.put(demoData.getField4(), idgStr);
            String replace = template
                        .replace("#{id}",  idgStr)
                        .replace("#{breed_id}", demoData.getField3())
                        .replace("#{pid}", "0")
                        .replace("#{level}", demoData.getField2())
                        .replace("#{tag_name_path}", demoData.getField5())
                        .replace("#{tag_name}", demoData.getField4())
                        .replace("#{tag_sort}", ++sort1 + "")
                        .replace("#{channel_name}", sheetName)
                    ;
                sb.append(replace);
        }
        List<ExcelDemo3> level2 = list.stream()
                .filter(d -> Objects.equals("2", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level2) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", map.get(items[0]))
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }
        List<ExcelDemo3> level3 = list.stream()
                .filter(d -> Objects.equals("3", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level3) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", map.get(items[1]))
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }

        List<ExcelDemo3> level4 = list.stream()
                .filter(d -> Objects.equals("4", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level4) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            String replace = template
                    .replace("#{id}",  idgStr)
                    .replace("#{breed_id}", demoData.getField3())
                    .replace("#{pid}", map.get(items[2]))
                    .replace("#{level}", demoData.getField2())
                    .replace("#{tag_name_path}", demoData.getField5())
                    .replace("#{tag_name}", demoData.getField4())
                    .replace("#{tag_sort}", ++sort1 + "")
                    .replace("#{channel_name}", sheetName)
                    ;
            sb.append(replace);
        }


        List<ExcelDemo3> level5 = list.stream()
                .filter(d -> Objects.equals("5", d.getField2()))
                .collect(Collectors.toList());
        for (ExcelDemo3 demoData : level5) {
            String idgStr = id.getAndIncrement() + "";
            String[] items = demoData.getField5().split(">");

            map.put(demoData.getField4(), idgStr);
            try{
                String replace = template
                        .replace("#{id}",  idgStr)
                        .replace("#{breed_id}", demoData.getField3())
                        .replace("#{pid}", map.get(items[3]))
                        .replace("#{level}", demoData.getField2())
                        .replace("#{tag_name_path}", demoData.getField5())
                        .replace("#{tag_name}", demoData.getField4())
                        .replace("#{tag_sort}", ++sort1 + "")
                        .replace("#{channel_name}", sheetName)
                        ;
                sb.append(replace);
            }catch (Exception e){
                log.error(JSON.toJSONString(demoData));
            }
        }
        FileUtil.writeString(sb.substring(0, sb.length() - 2) + ";", "C:\\Users\\pc\\Desktop\\" + sqlFileName, StandardCharsets.UTF_8);
        //log.info(sb.substring(0, sb.length() - 2) + ";");
    }

    public static void main(String[] args) {
        readExcelDemo1();
    }
}
