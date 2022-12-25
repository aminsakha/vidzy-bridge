package ir.vidzy.app.downloader;

import com.google.gson.Gson;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class DashResponse implements Serializable {
    @Expose
    @SerializedName("consumTopic")
    private String consumTopic;
    @Expose
    @SerializedName("produceTopic")
    private String produceTopic;
    @Expose
    @SerializedName("brokerAddress")
    private String brokerAddress;
    @Expose
    @SerializedName("size")
    private long size;
    @Expose
    @SerializedName("progressiveLink")
    private String progressiveLink;

    public DashResponse() {
    }

    public String getConsumTopic() {
        return this.consumTopic;
    }

    public String getProduceTopic() {
        return this.produceTopic;
    }

    public String getBrokerAddress() {
        return this.brokerAddress;
    }

    public long getSize() {
        return this.size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getProgressiveLink() {
        return this.progressiveLink;
    }

    public String toString() {
        return (new Gson()).toJson(this);
    }
}
