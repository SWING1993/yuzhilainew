package com.sharker.bean.group;

import android.os.Parcel;

public class Contact {
    private String name;
    private String number;
    private boolean isChecked;
    private boolean isSelected;


    public Contact(String name, String number) {
        this.name = name;
        this.number = number;
    }

    protected Contact(Parcel in) {
        name = in.readString();
        number = in.readString();
        isChecked = in.readByte() != 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
