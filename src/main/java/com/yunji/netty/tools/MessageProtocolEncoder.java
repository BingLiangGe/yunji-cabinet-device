package com.yunji.netty.tools;

import com.yunji.netty.domain.CabinetProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName MessageProtocolDecoder.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 返回给 设备端的 编码 类
 * 数据包格式
 * +——--------——+——-------——+——-------——+——-------——+——-------------------——+
 * |   同步头	|	 帧类	|	帧序号	|	长度		|			数据			|
 * +——--------——+——-------——+——-------——+——-------——+——-------------------——+
 * 2个字节		1个字节		2个字节		2个字节	(根据具体请情况 字节长度)
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-30 09:34:31		1.0					返回设备端编码器
 * @since JDK 1.8.0_202
 */
public class MessageProtocolEncoder extends MessageToByteEncoder<CabinetProtocol> {
    private static final Logger logs = LoggerFactory.getLogger(MessageProtocolEncoder.class);

    private static byte[] getByte(short s) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        try {
            DataOutputStream out = new DataOutputStream(stream);
            out.writeShort(s);
        } catch (IOException e) {
            logs.error("转换失败【{}】", s, e);
        }
        return stream.toByteArray();
    }

    @Override
    protected void encode(ChannelHandlerContext context, CabinetProtocol protocol, ByteBuf byteBuf) {
        try {
            byte[] heads = getByte(protocol.getHead());
            byteBuf.writeBytes(heads);
            byteBuf.writeByte(protocol.getCmd());
            byteBuf.writeBytes(Unpooled.copiedBuffer(protocol.getMessageId()));
            byte[] len = getByte(protocol.getLength());
            byteBuf.writeBytes(len);
            byteBuf.writeBytes(Unpooled.copiedBuffer(protocol.getContent()));
        } catch (Exception e) {
            logs.info("编码失败:{}", e.getMessage());
        }
    }
}
