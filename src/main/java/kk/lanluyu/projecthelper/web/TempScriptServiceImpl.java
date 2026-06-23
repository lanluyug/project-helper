package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.alibaba.excel.read.listener.PageReadListener;
import kk.lanluyu.projecthelper.model.temp.ExcelDemo1;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class TempScriptServiceImpl {



    public static void readExcelDemo1(){
        // 写法1：JDK8+ ,不用额外写一个DemoDataListener
        // since: 3.0.0-beta1
        String fileName = "C:\\Users\\pc\\Downloads\\贸易-资讯.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 这里默认每次会读取100条数据 然后返回过来 直接调用使用数据就行
        // 具体需要返回多少行可以在`PageReadListener`的构造函数设置
        AtomicReference<String> lastFirstBreed = new AtomicReference<>();
        AtomicReference<String> lastSecondBreed = new AtomicReference<>();
        AtomicReference<String> lastSecondBreedId = new AtomicReference<>();
        AtomicReference<String> lastFirstPart = new AtomicReference<>();
        StringBuilder sb = new StringBuilder();
        AtomicInteger count = new AtomicInteger(0);
        EasyExcel.read(fileName, ExcelDemo1.class, new PageReadListener<ExcelDemo1>(dataList -> {
            for (ExcelDemo1 demoData : dataList) {
                if(demoData.getFirstBreed() != null) {
                    lastFirstBreed.set(demoData.getFirstBreed());
                }else{
                    demoData.setFirstBreed(lastFirstBreed.get());
                }
                if(demoData.getSecondBreed() != null) {
                    lastSecondBreed.set(demoData.getSecondBreed());
                }else{
                    demoData.setSecondBreed(lastSecondBreed.get());
                }
                if(demoData.getSecondBreedId() != null) {
                    lastSecondBreedId.set(demoData.getSecondBreedId());
                }else{
                    demoData.setSecondBreedId(lastSecondBreedId.get());
                }
                if(demoData.getFirstPart() != null) {
                    lastFirstPart.set(demoData.getFirstPart());
                }else{
                    demoData.setFirstPart(lastFirstPart.get());
                }
//                log.info("读取到一条数据{}", JSON.toJSONString(demoData));
                sb.append("\nE")
                        .append(count.getAndAdd(1))
                        .append("(\"")
                        .append(demoData.getFirstBreed()).append("\",\"")
                        .append(demoData.getSecondBreed()).append("\",\"")
                        .append(demoData.getSecondBreedId()).append("\",\"")
                        .append(demoData.getFirstPart()).append("\",\"")
                        .append(demoData.getSecondPart()).append("\",\"")
                        .append(demoData.getSecondPartId())
                        .append("\"),");
            }
            log.info(sb.toString());
        }, 1000)).extraRead(CellExtraTypeEnum.MERGE).sheet().doRead();
    }

    public static void main(String[] args) {
        readExcelDemo1();
    }
}
