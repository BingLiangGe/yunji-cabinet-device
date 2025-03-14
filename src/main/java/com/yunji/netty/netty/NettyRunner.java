package com.yunji.netty.netty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static io.netty.channel.ChannelOption.*;

/**
 * 初始化Netty服务
 *
 * @author Administrator
 */
@Component
public class NettyRunner implements CommandLineRunner {
    private static final Logger logs = LoggerFactory.getLogger(NettyRunner.class);


    @Value("${netty.so.backlog}")
    private int backlog;

    @Value("${netty.so.sndbuf}")
    private int sndbuf;

    @Value("${netty.so.rcvbuf}")
    private int rcvbuf;

    @Value("${netty.port}")
    private int port;

    @Resource
    private NettyInitializer nettyInitializer;

    @Async
    @Override
    public void run(String... args) throws Exception {
        EventLoopGroup pGroup = new NioEventLoopGroup();
        EventLoopGroup cGroup = new NioEventLoopGroup(4);
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            //允许指定一个@link channeloption，用于创建@link channel实例后的@link channel。使用@code NULL值删除前一组@link channeloption。

            bootstrap.group(pGroup, cGroup)
                    // 指定使用的channel
                    .channel(NioServerSocketChannel.class)
                    // 端口信息
                    .localAddress(this.port)
                    // 绑定协议
                    .childOption(TCP_NODELAY, true)
                    // 保持链接
                    .childOption(SO_KEEPALIVE, true)
                    // 设置可连接队列
                    .option(SO_BACKLOG, backlog)
                    // 设置发送缓冲大小
                    .childOption(SO_SNDBUF, sndbuf)
                    // 这是接收缓冲大小
                    .childOption(SO_RCVBUF, rcvbuf)
                    .childHandler(nettyInitializer);
            logs.info("======netty server start success:【{}】======", port);

            // 服务器异步创建绑定
            ChannelFuture future = bootstrap.bind().sync();
            // 关闭服务器通道
            future.channel().closeFuture().sync();
        } finally {
            cGroup.shutdownGracefully().sync(); // 释放线程池资源
            pGroup.shutdownGracefully().sync();
        }
    }
}
