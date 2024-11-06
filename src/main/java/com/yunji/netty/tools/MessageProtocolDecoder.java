package com.yunji.netty.tools;

import com.yunji.netty.domain.CabinetProtocol;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.netty.tools
 * @FileName MessageProtocolDecoder.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 接收设备端的数据的解码器
 * 数据包格式
 * +——--------——+——-------——+——-------——+——-------——+——-------------------——+
 * |   同步头	|	 帧类	|	帧序号	|	长度		|			数据			|
 * +——--------——+——-------——+——-------——+——-------——+——-------------------——+
 * 2个字节		1个字节		2个字节		2个字节	(根据具体请情况 字节长度)
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2024-03-30 09:34:31		1.0					接收设备端解码器
 * @since JDK 1.8.0_202
 */
public class MessageProtocolDecoder extends ByteToMessageDecoder {
    private static final Logger logs = LoggerFactory.getLogger(MessageProtocolDecoder.class);

    private static final int BEAN_LEN = 2 + 1 + 2 + 2;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        try {
            CabinetProtocol protocol = new CabinetProtocol();

            int size = in.readableBytes();
            // 数据不足,不做处理
            if (BEAN_LEN > size) {
                return;
            }

            // PooledUnsafeDirectByteBuf
            // in.readInt();
            in.markReaderIndex();


            int beginIndex;
            while (true) {
                // 获取包头开始的index
                beginIndex = in.readerIndex();
                // 标记包头开始的index
                in.markReaderIndex();
                short frameHeader = in.readShort();
                protocol.setHead(frameHeader);
                // 读取到包头 开始处理后续数据
                if (ChannelHashMap.HEAD_DATA == frameHeader) {
                    break;
                }

                // 未读到包头，略过一个字节
                // 每次略过，一个字节，去读取，包头信息的开始标记
                in.resetReaderIndex();
                in.readByte();

                // 当略过，一个字节之后，
                // 数据包的长度，又变得不满足
                // 此时，应该结束。等待后面的数据到达
                if (in.readableBytes() < BEAN_LEN) {
                    return;
                }
            }

            // 剩余长度不足可读取数量[没有内容长度位]
            int readableCount = in.readableBytes();
            if (readableCount < BEAN_LEN - 1) {
                in.readerIndex(beginIndex);
                return;
            }

            byte frameType = in.readByte();

            byte[] frameSn = new byte[2];
            in.readBytes(frameSn);

            short businessDataSize = in.readShort();

            // 业务数据长度不足。继续等待数据。
            int dataSize = in.readableBytes();
            if (dataSize < businessDataSize) {
                in.readerIndex(beginIndex);
                return;
            }

            protocol.setCmd(frameType);
            protocol.setMessageId(frameSn);
            protocol.setLength(businessDataSize);
            if (businessDataSize > 0) {
                byte[] data = new byte[businessDataSize];
                in.readBytes(data);
                protocol.setContent(data);
            }
            out.add(protocol);
        } catch (Exception e) {
            logs.info("解码失败:{}", e.getMessage());
        }
    }

}
