package com.dwarfeng.dht.stack.bean.dto;

import com.dwarfeng.dht.stack.struct.Data;
import com.dwarfeng.subgrade.stack.bean.dto.Dto;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Date;
import java.util.Objects;

/**
 * 通用数据。
 *
 * <p>
 * 该类是 {@link Data} 接口在本项目中的通用实现。
 *
 * @author DwArFeng
 * @since 1.0.0
 */
public class GeneralData implements Dto, Data {

    private static final long serialVersionUID = 1419371070083630852L;
    
    private int channelId;
    private Date happenedDate;
    private int happenedDateNanoOffset;
    private Object value;

    public GeneralData() {
    }

    public GeneralData(int channelId, Date happenedDate, int happenedDateNanoOffset, Object value) {
        this.channelId = channelId;
        this.happenedDate = happenedDate;
        this.happenedDateNanoOffset = happenedDateNanoOffset;
        this.value = value;
    }

    @Override
    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    @Nonnull
    @Override
    public Date getHappenedDate() {
        return happenedDate;
    }

    public void setHappenedDate(Date happenedDate) {
        this.happenedDate = happenedDate;
    }

    @Override
    public int getHappenedDateNanoOffset() {
        return happenedDateNanoOffset;
    }

    public void setHappenedDateNanoOffset(int happenedDateNanoOffset) {
        this.happenedDateNanoOffset = happenedDateNanoOffset;
    }

    @Nullable
    @Override
    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        GeneralData that = (GeneralData) o;
        return channelId == that.channelId
                && happenedDateNanoOffset == that.happenedDateNanoOffset
                && Objects.equals(happenedDate, that.happenedDate)
                && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        int result = channelId;
        result = 31 * result + (happenedDate != null ? happenedDate.hashCode() : 0);
        result = 31 * result + happenedDateNanoOffset;
        result = 31 * result + (value != null ? value.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "GeneralData{" +
                "channelId=" + channelId +
                ", happenedDate=" + happenedDate +
                ", happenedDateNanoOffset=" + happenedDateNanoOffset +
                ", value=" + value +
                '}';
    }
}
