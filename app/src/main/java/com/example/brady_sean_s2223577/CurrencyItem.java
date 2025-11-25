package com.example.brady_sean_s2223577;

public class CurrencyItem {

    private String currencyName;
    private String currencyCode;
    private float rateToGBP;
    private String pubDate;
    private String description;
    private String title;
    private String link;

    public CurrencyItem() {}

    public String getCurrencyName() { return currencyName; }
    public void setCurrencyName(String currencyName) { this.currencyName = currencyName; }

    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public float getRateToGBP() { return rateToGBP; }
    public void setRateToGBP(float rateToGBP) { this.rateToGBP = rateToGBP; }

    public String getPubDate() { return pubDate; }
    public void setPubDate(String pubDate) { this.pubDate = pubDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    @Override
    public String toString() {
        return currencyCode + " : " + rateToGBP;
    }
}
