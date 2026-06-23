package kk.lanluyu.projecthelper.function;

import kk.lanluyu.projecthelper.core.domain.YesOrNoEnum;
import kk.lanluyu.projecthelper.function.impl.executor.*;
import kk.lanluyu.projecthelper.function.impl.exporter.HtmlToPdf6Fun;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author zzh
 * @date 2024/04/26
 */
@RequiredArgsConstructor
@Getter
public enum FunctionEnum {

    /**
     * 支持的功能清单
     */
    JAVA_STRING_EVAL("java代码多段+字符串拼接",
            "例如：\n输入：\"a\" + \"b\" + \"c\"\n输出：abc", YesOrNoEnum.NO, new JavaStringEval1Fun()),
    SQL_LOG_PARSE("日志打印的sql ?号处理",
            "复制后台日志，第一行输入一行带?的sql，第二行输入参数日志"
            , YesOrNoEnum.NO, new SqlLogParse2Fun()),
    PRODUCE_EASY_EXCEL_ENTITY("根据表头生成Easy Excel实体类",
            "输入一行表头，字段用制表符分隔；例如： 年份\t地区名称\t地区代码\t级别\t属省代码\t属省名称\t属市代码\t属市名称\t属县代码\t属县名称\t大中城市"
            , YesOrNoEnum.YES, new ProduceEasyExcelEntity3Fun()),
    FORMAT_TO_DATE("转换成时间格式",
            "例如输入：1600000000", YesOrNoEnum.NO, new FormatToDate4Fun()),
    PARSE_TO_TIMESTAMP("转换成时间戳",
            "例如输入：2024-04-27 17:57:07", YesOrNoEnum.NO, new ParseToTimestamp5Fun()),
    HTML_TO_PDF( "HTML转PDF", "输入完整HTML", YesOrNoEnum.NO, new HtmlToPdf6Fun()),
    IP_TO_REGION("ip归属地查询",
            "例如输入：111.75.192.2", YesOrNoEnum.NO, new IpToRegion7Fun()),
    AES_DECODE_MYSTEEL("密码解密",
            "", YesOrNoEnum.NO, new AesDecode8Fun()),
    InfoTransformFun("EBC资讯获取日期和sign",
            "EBC资讯根据appSecret获取日期和sign，若不输入信息，则默认appSecret=F47E15A264BE464797DB732D181EC083",
            YesOrNoEnum.NO, new InfoTransformFun()),
    URL_ENCODING("URL转义",
            "输入字符串并转义，使其能成为URL中的某个参数的值", YesOrNoEnum.NO, new UrlEncoding9Fun()),
    AES_ENCODING_MYSTEEL("密码加密",
            "EBC密码加密", YesOrNoEnum.NO, new AesEncode10Fun()),
    RANDOM_PASSWORD("随机密码生成",
            "输入密码长度，生成指定长度的随机密码，包含大小写字母、数字和特殊字符，例如：16", YesOrNoEnum.NO, new RandomPasswordFun()),
    ;
    /**
     * 8、cron表达式
     */
    private final String name;
    private final String desc;
    private final YesOrNoEnum isDelete;
    private HpExecutor singleExecutor;
    private HpExporter singleExporter;

    FunctionEnum(String name, String desc, YesOrNoEnum isDelete, HpExecutor singleExecutor){
        this.name = name;
        this.desc = desc;
        this.isDelete = isDelete;
        this.singleExecutor = singleExecutor;
    }

    FunctionEnum(String name, String desc, YesOrNoEnum isDelete, HpExporter singleExporter){
        this.name = name;
        this.desc = desc;
        this.isDelete = isDelete;
        this.singleExporter = singleExporter;
    }

}
