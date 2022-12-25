package ir.vidzy.app.downloader;

import com.google.gson.Gson;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class TopicResponse implements Serializable {
    @Expose
    @SerializedName("controlTopic")
    private String controlTopic;
    @Expose
    @SerializedName("streamTopic")
    private String streamTopic;
    @Expose
    @SerializedName("brokerAddress")
    private String brokerAddress;

    public TopicResponse(String controlTopic, String streamTopic) {
        this.controlTopic = controlTopic;
        this.streamTopic = streamTopic;
    }

    public String getControlTopic() {
        return this.controlTopic;
    }

    public TopicResponse setControlTopic(String controlTopic) {
        this.controlTopic = controlTopic;
        return this;
    }

    public String getStreamTopic() {
        return this.streamTopic;
    }

    public TopicResponse setStreamTopic(String streamTopic) {
        this.streamTopic = streamTopic;
        return this;
    }

    public String toString() {
        return (new Gson()).toJson(this);
    }

    public String getBrokerAddress() {
        return this.brokerAddress;
    }

    public void setBrokerAddress(String brokerAddress) {
        this.brokerAddress = brokerAddress;
    }
}
