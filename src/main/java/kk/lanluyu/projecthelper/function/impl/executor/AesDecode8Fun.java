package kk.lanluyu.projecthelper.function.impl.executor;

import kk.lanluyu.projecthelper.core.util.AesEncodeUtil;
import kk.lanluyu.projecthelper.function.HpExecutor;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AesDecode8Fun implements HpExecutor {
    @Override
    public RunVo execute(RunDto runDto) {
        String text = AesEncodeUtil.decrypt(runDto.getText());
        log.info(text);
        return new RunVo(text);
    }

    public static void main(String[] args) {
        System.out.println(AesEncodeUtil.decrypt("U8ddFMRCbJPDkR6MlqT/vw=="));
    }
}
