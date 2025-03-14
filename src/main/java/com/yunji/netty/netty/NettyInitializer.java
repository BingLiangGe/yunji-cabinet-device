package com.yunji.netty.netty;

import com.yunji.netty.tools.MessageProtocolDecoder;
import com.yunji.netty.tools.MessageProtocolEncoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.EventExecutorGroup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName ChannelTable.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 链接初始化
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2020-12-25 09:34:31		1.0					通道表
 * @since JDK 1.8.0_202
 */
@Component
public class NettyInitializer extends ChannelInitializer<SocketChannel> {
    private static final EventExecutorGroup executor = new DefaultEventExecutorGroup(20);
    @Value("${netty.time.all}")
    private long all;

    @Value("${netty.time.reader}")
    private long reader;

    @Value("${netty.time.writer}")
    private long writer;

    @Resource
    private NettyHandler nettyHandler;

    @Override
    protected void initChannel(SocketChannel channel) {
        channel.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
        // 监测心跳时间
        channel.pipeline().addLast("ping", new IdleStateHandler(reader, writer, all, TimeUnit.SECONDS));
        // 解码器
        channel.pipeline().addLast(new MessageProtocolDecoder());
        channel.pipeline().addLast(new MessageProtocolEncoder());
        channel.pipeline().addLast(executor,nettyHandler);
    }
}
