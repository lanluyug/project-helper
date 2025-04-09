package kk.lanluyu.projecthelper.function.impl.executor;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import kk.lanluyu.projecthelper.function.HpExecutor;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import lombok.extern.slf4j.Slf4j;
import org.dromara.hutool.core.text.StrUtil;
import org.springframework.util.DigestUtils;

import java.util.*;
import java.util.stream.Collectors;
@Slf4j
public class InfoTransformFun implements HpExecutor {
    public static void main(String[] args) {
        String appSecret =  "936AF6E80F8F4E80B41DD5D14BC55CF5";
        long time = System.currentTimeMillis();
        String sign = transformToSign("1.0.0", time, appSecret, "/cms_article_api/queryArticles");
        log.info("sign:{}",sign);
        log.info("time:{}",time);
    }
    @Override
    public RunVo execute(RunDto runDto) {
        String appSecret = runDto.getText();
        if(StrUtil.isEmpty(appSecret)){
            appSecret = "F47E15A264BE464797DB732D181EC083";
        }
        long time = System.currentTimeMillis();
        String sign = transformToSign("1.0.0", time, appSecret, "/cms_article_api/queryArticleByMessage");

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("sign", sign);
        jsonObject.put("time", time);

        return new RunVo(JSON.toJSONString(jsonObject));
    }


    public static String transformToSign(String version, Long timestamp, String appSecret, String path) {
        Map<String, String> map = new HashMap<>();
        map.put("timestamp", timestamp + "");
        map.put("path", path);
        map.put("version", version);
        List<String> storedKeys = Arrays.stream(map.keySet()
                        .toArray(new String[]{}))
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
        String sign = storedKeys.stream().map(key -> key + map.get(key)).collect(Collectors.joining()).concat(appSecret);
        return DigestUtils.md5DigestAsHex(sign.getBytes()).toUpperCase();
    }
}
