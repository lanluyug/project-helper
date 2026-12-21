package kk.lanluyu.projecthelper.web;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import kk.lanluyu.projecthelper.model.dos.IndexCodeData;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SqlGenerator {

    // 固定字段值
    private static final int FRAME_ID = -6006;
    private static final String PRO_CODE = "PD_01";
    private static final int IS_PUBLISH = 1;
    private static final int IS_DELETE = 1;
    private static final String CREATE_USER_ID = "40284f81686e65c101686e723f357672";
    private static final String UPDATE_USER_ID = "63b887be3010457abf4a7213b7903753";
    private static final String FIXED_TIME = "2025-09-11 11:11:46";

    public static void main(String[] args) {
        String excelFilePath = "D:/index_codes.xlsx"; // Excel文件路径
        String sqlOutputPath = "D:/generated_sql.sql"; // 生成的SQL文件路径

        List<String> indexCodes = readExcel(excelFilePath);
        generateSqlFile(indexCodes, sqlOutputPath);
        
        System.out.println("SQL文件生成完成！共生成 " + indexCodes.size() + " 条记录。");
    }

    /**
     * 读取Excel第一列数据
     */
    private static List<String> readExcel(String filePath) {
        List<String> indexCodes = new ArrayList<>();
        
        EasyExcel.read(filePath, IndexCodeData.class, new ReadListener<IndexCodeData>() {
            @Override
            public void invoke(IndexCodeData data, AnalysisContext context) {
                if (data.getIndexCode() != null && !data.getIndexCode().trim().isEmpty()) {
                    indexCodes.add(data.getIndexCode().trim());
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                System.out.println("Excel读取完成，共 " + indexCodes.size() + " 条数据");
            }
        }).sheet().headRowNumber(0).doRead();

        return indexCodes;
    }

    /**
     * 生成SQL文件
     */
    private static void generateSqlFile(List<String> indexCodes, String outputPath) {
        StringBuilder sqlBuilder = new StringBuilder();
        
        // SQL头部
        sqlBuilder.append("-- 批量插入 mb_df_metadata_0002 表数据\n");
        sqlBuilder.append("-- 生成时间：").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sqlBuilder.append("-- 共 ").append(indexCodes.size()).append(" 条记录\n\n");
        
        sqlBuilder.append("INSERT INTO mysteel_hygg.mb_df_metadata_0002 (\n");
        sqlBuilder.append("    MS_ID, FRAME_ID, INDEX_CODE, PRO_CODE, PRIORITY, \n");
        sqlBuilder.append("    IS_PUBLISH, IS_DELETE, CREATE_TIME, CREATE_USER_ID, \n");
        sqlBuilder.append("    CREATE_USER_NAME, SOURCE_UPDATE_TIME, UPDATE_USER_ID, \n");
        sqlBuilder.append("    UPDATE_USER_NAME, UPDATE_TIME\n");
        sqlBuilder.append(") VALUES\n");

        // 生成每条记录的VALUES
        for (int i = 0; i < indexCodes.size(); i++) {
            String indexCode = indexCodes.get(i);
            String msId = generateMsId(); // 生成32位UUID
            int priority = i + 1; // PRIORITY从1开始自增
            
            sqlBuilder.append("    ('")
                    .append(msId).append("', ")
                    .append(FRAME_ID).append(", '")
                    .append(indexCode).append("', '")
                    .append(PRO_CODE).append("', ")
                    .append(priority).append(", ")
                    .append(IS_PUBLISH).append(", ")
                    .append(IS_DELETE).append(", '")
                    .append(FIXED_TIME).append("', '")
                    .append(CREATE_USER_ID).append("', ")
                    .append("null, '")
                    .append(FIXED_TIME).append("', '")
                    .append(UPDATE_USER_ID).append("', ")
                    .append("null, '")
                    .append(FIXED_TIME).append("')");
            
            // 如果不是最后一条，添加逗号
            if (i < indexCodes.size() - 1) {
                sqlBuilder.append(",\n");
            } else {
                sqlBuilder.append(";\n");
            }
        }

        // 写入文件
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(sqlBuilder.toString());
        } catch (IOException e) {
            System.err.println("写入SQL文件失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 生成32位UUID（无横杠）
     */
    private static String generateMsId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}