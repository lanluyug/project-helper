package kk.lanluyu.projecthelper.function.impl.executor;

import kk.lanluyu.projecthelper.core.util.AesEncodeUtil;
import kk.lanluyu.projecthelper.function.HpExecutor;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AesEncode10Fun implements HpExecutor {
    @Override
    public RunVo execute(RunDto runDto) throws Exception {
        String text = AesEncodeUtil.encrypt(runDto.getText());
        log.info(text);
        return new RunVo(text);
    }
}
