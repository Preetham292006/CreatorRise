package com.example.creatorrise.data.remote.dto.studio;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TitleCaptionResponse {

    @SerializedName("titles")
    private List<String> titles;

    @SerializedName("caption")
    private String caption;

    @SerializedName("description")
    private String description;

    @SerializedName("hashtags")
    private List<String> hashtags;

    @SerializedName("keywords")
    private List<String> keywords;

    @SerializedName("call_to_action")
    private String callToAction;

    public TitleCaptionResponse() {}

    public TitleCaptionResponse(List<String> titles, String caption, String description,
                                List<String> hashtags, List<String> keywords, String callToAction) {
        this.titles = titles;
        this.caption = caption;
        this.description = description;
        this.hashtags = hashtags;
        this.keywords = keywords;
        this.callToAction = callToAction;
    }

    public List<String> getTitles() { return titles; }
    public void setTitles(List<String> titles) { this.titles = titles; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getHashtags() { return hashtags; }
    public void setHashtags(List<String> hashtags) { this.hashtags = hashtags; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public String getCallToAction() { return callToAction; }
    public void setCallToAction(String callToAction) { this.callToAction = callToAction; }
}
