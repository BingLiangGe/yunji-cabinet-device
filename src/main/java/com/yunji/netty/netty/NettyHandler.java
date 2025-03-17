package com.yunji.netty.netty;

import com.yunji.netty.business.InteractBusiness;
import com.yunji.netty.cache.RedisCache;
import com.yunji.netty.constant.CacheCode;
import com.yunji.netty.domain.CabinetProtocol;
import com.yunji.netty.service.ICabinetService;
import com.yunji.netty.tools.ChannelHashMap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;

import static com.yunji.netty.constant.LockCacheConstant.CABINET_UPGRADE_LOCK;
import static io.netty.handler.timeout.IdleState.READER_IDLE;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName ChannelTable.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 通道表
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2020-12-25 09:34:31		1.0					通道表
 * @since JDK 1.8.0_202
 */
@Sharable
@Component
public class NettyHandler extends SimpleChannelInboundHandler<CabinetProtocol> {
    private static final Logger logs = LoggerFactory.getLogger(NettyHandler.class);
//    private static final ExecutorService executor = new ThreadPoolExecutor(50,
//            100,
//            0L,
//            TimeUnit.MILLISECONDS,
//            new LinkedBlockingQueue<>(100000));
    @Resource
    private InteractBusiness business;
    @Resource
    private ICabinetService containerService;
    @Autowired
    private RedisCache redisCache;

    @Override
    public void channelRead0(ChannelHandlerContext ctx, CabinetProtocol protocol) {
//        executor.submit(() ->
//        {
            try {
                business.handler(ctx, protocol);
            } catch (Exception e) {
                logs.error(e.getMessage(), e);
//                ctx.close();
            }
//        });
    }

    /**
     * @param ctx 通道管理器上下文
     * @Title channelReadComplete
     * @Desc 通道读取完成
     * @Date 2024-08-01 10:53:10.882
     */
    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) {
        ctx.flush();
    }

    /**
     * @param ctx 通道管理器上下文
     * @Title channelInactive
     * @Desc 通道中断
     * @Date 2024-08-01 10:51:52.657
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        String code = ChannelHashMap.get(channel);
        containerService.cabinetOffline(code, new Date());
        logs.info("【智能柜】链接中断：{}", code);
        super.channelInactive(ctx);
        ChannelHashMap.remove(channel);
        ctx.close();
    }

    /**
     * @param ctx 通道管理器上下文
     * @Title channelActive
     * @Desc 通道激活处理
     * @Date 2024-08-01 10:50:16.382
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        logs.info("【智能柜】创建链接：{}", ctx.channel().remoteAddress());
        // 看缓存有没有需要升级的
        ctx.write("xxx");
    }

    /**
     * @param ctx 通道管理器上下文
     * @param evt 事件信息
     * @Title timeout
     * @Desc 读取超时处理
     * @Date 2024-07-30 17:34:26.302
     */
    private void timeout(ChannelHandlerContext ctx, Object evt) {
        if (!(evt instanceof IdleStateEvent)) {
            return;
        }
        IdleStateEvent event = (IdleStateEvent) evt;
        if (!READER_IDLE.equals(event.state())) {
            return;
        }
        String code = ChannelHashMap.get(ctx.channel());

        if (redisCache.hasKey(CABINET_UPGRADE_LOCK + code)){
            logs.info("升级中，不中断链接:{}",code);
            return;
        }
        // 修改货柜离线状态
//        Channel channel = ctx.channel();
//        if (channel != null && channel.isActive()) {
//            if (redisCache.hasKey(CacheCode.CONTAINER_SLEEP + code)) {
//                return;
//            }
//        }

        logs.info("【智能柜】链接超时：{}", code);
        containerService.cabinetOffline(code ,new Date());
        ChannelHashMap.remove(ctx.channel());
        ctx.close();
    }

    /**
     * @param ctx   通道管理器上下文
     * @param event 用户事件信息
     * @Title userEventTriggered
     * @Desc 用户事件触发器
     * @Date 2024-08-01 10:45:52.343
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object event) throws Exception {
        timeout(ctx, event);
        super.userEventTriggered(ctx, event);
    }

    /**
     * @param ctx   通道管理器上下文
     * @param cause 错误原因
     * @Title exceptionCaught
     * @Desc 链接国务处理
     * @Date 2024-08-01 10:48:21.022
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logs.info("【智能柜】链接错误：{}", cause.getMessage());
    }
}
