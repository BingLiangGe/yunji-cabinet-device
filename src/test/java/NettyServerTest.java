import com.alibaba.fastjson2.JSONObject;
import com.yunji.netty.domain.CabinetProtocol;
import com.yunji.netty.tools.MessageProtocolDecoder;
import com.yunji.netty.tools.MessageProtocolEncoder;
import com.yunji.netty.util.TimeUtils;
import com.yunji.netty.util.UUIDUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.junit.Test;

import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

import static com.yunji.netty.tools.ChannelHashMap.HEAD_DATA;


public class NettyServerTest {
    // private static final String host = "192.168.0.106";
    private static final String host = "127.0.0.1";
    private static final int port = 7001;
    private static final int threadCount = 1;

    // String data = "{\"sn\":\"M332Y11BHD022200093\"}";

    @Test
    public void test() throws InterruptedException {
        ThreadFactory threadFactory = new CustomThreadFactory("售卖柜-");
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(threadCount, threadFactory);
        EventLoopGroup workerGroup = new NioEventLoopGroup();
        for (int i = 0; i < threadCount; i++) {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(workerGroup)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .handler(new ChannelInitializer<Channel>() {
                        @Override
                        protected void initChannel(Channel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new TestClientHandle()); // 添加自定义处理器
                            pipeline.addLast(new MessageProtocolDecoder());
                            pipeline.addLast(new MessageProtocolEncoder());
                        }
                    });
            ChannelFuture channelFuture = bootstrap.connect(host, port);
            Channel channel = channelFuture.sync().channel();
            JSONObject jsonObject = new JSONObject();
            String sn = UUIDUtils.simpleUUID().substring(0, 8);
            jsonObject.put("sn", "M332Y11AHD040111339");
            jsonObject.put("sign", "27d951c07e99db63c4d9eacad61245c1");
            jsonObject.put("num", "6");
            jsonObject.put("isopen", 1);

            String message = jsonObject.toString();
            executorService.scheduleAtFixedRate(() -> {
                long id = Thread.currentThread().getId();
                if (id % 5 == 0) {
                    System.out.println(TimeUtils.parseDateToStr("HH:MM:ss", new Date()) + "__||__" +
                            Thread.currentThread().getName() + "任务阻塞10秒");
                    try {
                        Thread.sleep(10000L);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                System.out.println(TimeUtils.parseDateToStr("HH:MM:ss", new Date()) + "__||__" +
                        Thread.currentThread().getName() + "发送消息：" + message);
                CabinetProtocol pongProtocol = new CabinetProtocol(HEAD_DATA, (byte) 0x02, "t523".getBytes(), (short) message.length(), message.getBytes());
                channel.writeAndFlush(pongProtocol);
            }, 0, 30, TimeUnit.SECONDS);
        }
        while (!executorService.isShutdown()) {
            System.out.println("任务还在监听中");
            Thread.sleep(5000L);
        }
    }
}

class TestClientHandle extends SimpleChannelInboundHandler<ByteBuf> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) throws Exception {
        int magicNumber = msg.readInt();
        int version = msg.readInt();
        int totalLen = msg.readInt();
        if (msg.readableBytes() < totalLen) {
            return; // 数据不足，等待更多数据
        }
        byte[] contentBytes = new byte[totalLen];
        msg.readBytes(contentBytes);
        String response = new String(contentBytes);
        System.out.println("服务器返回: MagicNumber=" + magicNumber +
                ", Version=" + version + ", Content=" + response);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        System.out.println("退出程序，链接断开");
        ctx.close(); // Close the client channel
        System.exit(0); // Close the program
    }
}

class CustomThreadFactory implements ThreadFactory {
    private final String threadNamePrefix;

    public CustomThreadFactory(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
    }

    @Override
    public Thread newThread(Runnable r) {
        Thread thread = new Thread(r);
        thread.setName(threadNamePrefix + thread.getId());
        return thread;
    }
}
