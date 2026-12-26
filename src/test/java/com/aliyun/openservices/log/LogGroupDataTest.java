package com.aliyun.openservices.log;

import com.aliyun.openservices.log.common.FastLogGroup;
import com.aliyun.openservices.log.common.LogGroupData;
import com.aliyun.openservices.log.common.Logs;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class LogGroupDataTest {
    private static Logs.LogGroup group(String topic, int time) {
        return Logs.LogGroup.newBuilder().setTopic(topic)
                .addLogs(Logs.Log.newBuilder().setTime(time)
                        .addContents(Logs.Log.Content.newBuilder().setKey("status").setValue("ok")))
                .build();
    }

    @Test
    public void fastViewReadsProtobufGroup() throws Exception {
        Logs.LogGroup group = group("orders", 123);
        LogGroupData data = new LogGroupData(group);
        FastLogGroup fast = data.getFastLogGroup();

        assertEquals(group.getLogsCount(), fast.getLogsCount());
        assertEquals("orders", fast.getTopic());
        assertEquals(123, fast.getLogs(0).getTime());
        assertEquals("ok", fast.getLogs(0).getContents(0).getValue());
        assertEquals(group.getSerializedSize(), data.getRawSize());
        assertSame(fast, data.GetFastLogGroup());
        assertSame(group, data.GetLogGroup());
    }

    @Test
    public void replacingGroupInvalidatesViewsOfOriginalSlice() throws Exception {
        byte[] bytes = group("old", 123).toByteArray();
        byte[] batch = new byte[bytes.length + 6];
        System.arraycopy(bytes, 0, batch, 3, bytes.length);
        LogGroupData data = new LogGroupData(batch, 3, bytes.length, "request");
        assertEquals("old", data.GetLogGroup().getTopic());
        assertSame(batch, data.getFastLogGroup().getRawBytes());
        assertEquals(123, data.GetAllLogs().get(0).GetTime());

        Logs.LogGroup replacement = group("new topic", 456);
        data.SetLogGroup(replacement);
        assertEquals("new topic", data.getFastLogGroup().getTopic());
        assertEquals(456, data.GetAllLogs().get(0).GetTime());
        assertEquals(replacement.getSerializedSize(), data.getRawSize());
    }
}
