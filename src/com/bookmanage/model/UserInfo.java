package com.bookmanage.model;

/**
 * 用户信息实体类
 */
public class UserInfo {

    private int id;
    private String username;
    private String pwd;
    private String role;
    private String nickname;
    private String introduce;

    public UserInfo() {
    }

    public UserInfo(String username, String pwd, String role, String nickname, String introduce) {
        this.username = username;
        this.pwd = pwd;
        this.role = role;
        this.nickname = nickname;
        this.introduce = introduce;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getIntroduce() {
        return introduce;
    }

    public void setIntroduce(String introduce) {
        this.introduce = introduce;
    }

    @Override
    public String toString() {
        return "UserInfo{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", nickname='" + nickname + '\'' +
                '}';
    }
}
