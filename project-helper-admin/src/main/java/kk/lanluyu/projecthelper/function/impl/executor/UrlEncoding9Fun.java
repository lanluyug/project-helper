package kk.lanluyu.projecthelper.function.impl.executor;

import kk.lanluyu.projecthelper.function.HpExecutor;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import lombok.extern.slf4j.Slf4j;

import java.net.URLEncoder;

@Slf4j
public class UrlEncoding9Fun implements HpExecutor {
    @Override
    public RunVo execute(RunDto runDto) {
        String text = URLEncoder.encode(runDto.getText());
        log.info(text);
        return new RunVo(text);
    }

}
