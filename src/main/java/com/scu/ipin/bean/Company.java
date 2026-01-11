package com.scu.ipin.bean;

public class Company {
    private int companyId;
    private int userId;
    private String name;
    private String area;
    private String size;
    private String type;
    private String brief;
    private String companyImg;
    private int viewCount;

    // 构造方法
    public Company() {}

    public Company(int userId, String name, String area, String size, String type, String brief) {
        this.userId = userId;
        this.name = name;
        this.area = area;
        this.size = size;
        this.type = type;
        this.brief = brief;
        this.viewCount = 0;
    }

    // Getter 和 Setter
    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBrief() { return brief; }
    public void setBrief(String brief) { this.brief = brief; }

    public String getCompanyImg() { return companyImg; }
    public void setCompanyImg(String companyImg) { this.companyImg = companyImg; }

    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }

    @Override
    public String toString() {
        return "Company{" +
                "companyId=" + companyId +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", area='" + area + '\'' +
                ", size='" + size + '\'' +
                ", type='" + type + '\'' +
                ", brief='" + brief + '\'' +
                ", companyImg='" + companyImg + '\'' +
                ", viewCount=" + viewCount +
                '}';
    }
}
