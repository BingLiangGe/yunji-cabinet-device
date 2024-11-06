import com.yunji.netty.CabinetDeviceApplication;
import com.yunji.netty.domain.ContainerDO;
import com.yunji.netty.mapper.ICabinetMapper;
import com.yunji.netty.util.JsonUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @author : peter-zhu
 * @date : 2024/11/2 16:52
 * @description : TODO
 **/

@RunWith(SpringRunner.class)
@SpringBootTest(classes = CabinetDeviceApplication.class)
@ActiveProfiles("test")
public class MapperTest {

    @Resource
    private ICabinetMapper ICabinetMapper;

    @Test
    public void test() {
        ContainerDO container = ICabinetMapper.getContainer("861561065606948");
        System.out.println(container);
        System.out.println(JsonUtil.toJsonString(container));
    }
}
