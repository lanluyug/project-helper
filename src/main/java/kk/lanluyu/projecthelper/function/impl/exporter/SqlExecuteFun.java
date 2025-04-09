package kk.lanluyu.projecthelper.function.impl.exporter;

import kk.lanluyu.projecthelper.function.HpExecutor;
import kk.lanluyu.projecthelper.function.HpExporter;
import kk.lanluyu.projecthelper.model.dto.ExportDto;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SqlExecuteFun implements HpExporter {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Override
    public void export(ExportDto runDto, HttpServletResponse response) {
        executeDynamicSql(runDto.getText());
        String tableName = extractTableName(runDto.getText());

    }

    private void aa(String tableName){
        jdbcTemplate.queryForList("select COLUMN_NAME, DATA_TYPE, IS_NULLABLE,COLUMN_COMMENT from INFORMATION_SCHEMA.COLUMNS where TABLE_NAME = " + tableName)
                .forEach(row -> {});
    }

    private String extractTableName(String sql) {
        // 正则表达式匹配建表语句中的表名
        String regex = "(?i)CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?([\\w.]+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(sql);

        if (matcher.find()) {
            return matcher.group(1); // 返回表名
        }
        return null; // 未找到表名
    }


    private List<Map<String, Object>> executeDynamicSql(String rawSql) {
        // 安全校验（参考网页1的安全约束）
        // validateSql(rawSql);

        // 添加分页限制
        String safeSql = appendLimitClause(rawSql);
        log.info("执行SQL：{}", safeSql);
        // 执行查询
        return jdbcTemplate.queryForList(safeSql);
    }

    private String appendLimitClause(String sql) {
        // 移除末尾分号
        String normalizedSql = sql.replaceAll(";\\s*$", "");
        if (!normalizedSql.toLowerCase().contains("limit")
                && normalizedSql.toLowerCase().contains("select")) {
            return normalizedSql + " LIMIT 100";
        }
        return normalizedSql;
    }

}
