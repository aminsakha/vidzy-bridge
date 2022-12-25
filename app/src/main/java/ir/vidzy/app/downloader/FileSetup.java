package ir.vidzy.app.downloader;

public class FileSetup {
    private final String videoAddress;
    private final int quality;
    private final boolean mobile = false;
    private final long size;
    private final boolean progressive = true;
    private String progressiveLink;

    public String getProgressiveLink() {
        return this.progressiveLink;
    }

    public long getSize() {
        return this.size != 0L ? this.size : 15000000L;
    }

    public String getVideoAddress() {
        return this.videoAddress;
    }

    public String getUrl(String serverurl, String clientId) {
        String url = serverurl + "register/?token=" + clientId + "&hashFile=" + this.videoAddress + "&quality=" + this.quality + "&mobile=" + false + "&progressive=" + true;
        return url;
    }

    public FileSetup(FileSetup.Builder builder) {
        this.videoAddress = builder.videoAddress;
        this.quality = builder.quality;
        this.size = builder.size;
        this.progressiveLink = builder.progressiveLink;
    }

    public static class Builder {
        private String videoAddress;
        private int quality = 240;
        private long size = 0L;
        private String progressiveLink = null;

        public Builder() {
        }

        public FileSetup build(String videoAddress) {
            this.videoAddress = videoAddress;
            return new FileSetup(this);
        }

        public FileSetup.Builder setSize(long size) {
            this.size = size;
            return this;
        }

        public FileSetup.Builder setProgressiveLink(String progressiveLink) {
            this.progressiveLink = progressiveLink;
            return this;
        }

        public FileSetup build() {
            return new FileSetup(this);
        }
    }
}

