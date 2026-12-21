package kk.lanluyu.projecthelper.web;

import com.alibaba.fastjson2.JSON;
import kk.lanluyu.projecthelper.core.domain.CommonException;
import kk.lanluyu.projecthelper.core.domain.CommonResponse;
import kk.lanluyu.projecthelper.model.dto.ExportDto;
import kk.lanluyu.projecthelper.model.dto.RunDto;
import kk.lanluyu.projecthelper.model.vo.ConvertSupportVo;
import kk.lanluyu.projecthelper.model.vo.OptionVo;
import kk.lanluyu.projecthelper.model.vo.RunVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author zzh
 * @date 2024-04-26
 */
@RestController
@RequestMapping("web")
public class WebController {

    @Autowired
    private WebService webService;

    @Autowired
    private FileConvertService fileConvertService;

    @PostMapping("run")
    public CommonResponse<RunVo> run(@RequestBody RunDto runDto) throws Exception {
        return webService.run(runDto);
    }

    @GetMapping("listMode")
    public CommonResponse<List<OptionVo>> listMode(){
        return webService.listMode();
    }

    @PostMapping("export")
    public void export(HttpServletResponse response, @RequestBody ExportDto exportDto){
        webService.export(response, exportDto);
    }

    @GetMapping("convertSupport")
    public CommonResponse<List<ConvertSupportVo>> convertSupport(){
        return CommonResponse.success(fileConvertService.support());
    }

    @PostMapping("convert")
    public void convert(HttpServletResponse response,
                        @RequestParam("file") MultipartFile file,
                        @RequestParam("sourceType") String sourceType,
                        @RequestParam("targetType") String targetType) {
        try {
            fileConvertService.convert(file, sourceType, targetType, response);
        } catch (CommonException e) {
            // CommonException用errorMsg存错误信息，Throwable的message未赋值
            writeJsonError(response, e.getErrorMsg());
        } catch (Exception e) {
            writeJsonError(response, "转换失败：" + e.getMessage());
        }
    }

    /**
     * 文件转换失败时以JSON返回错误信息，方便前端识别
     */
    private void writeJsonError(HttpServletResponse response, String message) {
        response.reset();
        response.setContentType("application/json;charset=utf-8");
        try {
            response.getOutputStream().write(JSON.toJSONBytes(CommonResponse.simpleFail(message)));
        } catch (Exception ignored) {
        }
    }
}
