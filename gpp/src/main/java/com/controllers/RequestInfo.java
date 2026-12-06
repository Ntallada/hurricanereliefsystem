package com.controllers;

import com.model.ReliefRequest;
import com.model.User;
import com.model.UserList;

/** small helpers for showing a relief request on the volunteer screens */
final class RequestInfo {

    private RequestInfo() {
    }

    static String shortId(ReliefRequest request) {
        String id = String.valueOf(request.getRequestId());
        return (id.length() > 4 ? id.substring(0, 4) : id).toUpperCase();
    }

    static String firstName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "the requester";
        }
        int space = fullName.indexOf(' ');
        return space > 0 ? fullName.substring(0, space) : fullName;
    }

    static String orBlank(String text) {
        return text == null ? "" : text;
    }

    // the phone number saved on the victim's account, or null if there isn't one
    static String victimPhone(String fullName) {
        for (User user : UserList.getInstance().getUsers()) {
            if ((user.getFirstName() + " " + user.getLastName()).equals(fullName)) {
                return user.getPhoneNumber();
            }
        }
        return null;
    }
}
