package com.model;

import java.util.ArrayList;

/**
 * The "front door" to the program.
 */
public class HurricaneReliefFacade {

    private UserList users; // list of all users from user.json
    private User currentUser; // the person who is logged in
    private ReliefRequestList requests;
    private ShelterList shelters; // list of all shelters from shelters.json

    private static HurricaneReliefFacade instance; // the only facade

    private HurricaneReliefFacade() {
        users = UserList.getInstance(); // gets shared the user list
        requests = ReliefRequestList.getInstance();
        shelters = ShelterList.getInstance();
    }

    public static HurricaneReliefFacade getInstance() { // public making it the only way to get the facade from other classes
        if (instance == null) {
            instance = new HurricaneReliefFacade();
        }
        return instance;
    }

    // logs someone in, returns true if it worked, false if it did not.
    public boolean login(String email, String password) {
        User user = users.getUserByEmail(email);
        if (user != null && user.login(password)) {
            currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        // only works when someone is logged in
        if (currentUser != null) {
            currentUser.logout();
            currentUser = null; // says no one is logged in anymore
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // creates a new account
    public boolean signUp(String type, String firstName, String lastName, int age, String phoneNumber,
                          String email, String password, Languages language, String currentLocation) {
        return users.addUser(type, firstName, lastName, age, phoneNumber, email, password, language, currentLocation);
    }

    // a victim submits a relief request; returns null if nobody or a non-victim is logged in
    public ReliefRequest submitRequest(String location, String aidType, String specialRequests,
                                       UrgencyLevel urgencyLevel, int numberOfPeople,
                                       boolean medicalNeeded, String petName, String petType) {

        if (!(currentUser instanceof Victim)) {
            return null;
        }

        Victim victim = (Victim) currentUser;
        String victimName = victim.getFirstName() + " " + victim.getLastName();
        ReliefRequest request = victim.createReliefRequest(victimName, location, aidType, specialRequests,
                urgencyLevel, numberOfPeople, medicalNeeded, petName, petType);
        requests.addRequest(request);
        return request;
    }

    public ArrayList<ReliefRequest> getAllRequests() {
        return requests.getRequests();
    }

    public boolean completeRequest(ReliefRequest request) {
        if (!(currentUser instanceof ShelterManager) || request == null) {
            return false;
        }
        String previousStatus = request.getStatus();
        request.updateStatus(request.getUrgencyLevel(), "COMPLETED");
        if (!DataWriter.saveRequests(requests.getRequests())) {
            request.updateStatus(request.getUrgencyLevel(), previousStatus);
            return false;
        }
        return true;
    }

    // --- Shelters ---
    public ArrayList<Shelter> getShelters() {
        return shelters != null && shelters.getShelters() != null
                ? shelters.getShelters()
                : new ArrayList<>();
    }

    public Shelter getShelterByName(String name) {
        if (name == null) {
            return null;
        }
        for (Shelter shelter : getShelters()) {
            if (shelter != null && name.equalsIgnoreCase(shelter.getName())) {
                return shelter;
            }
        }
        return null;
    }

    public boolean cancelRequest(ReliefRequest request) {
        if (!(currentUser instanceof Victim) || request == null) {
            return false;
        }
        String owner = currentUser.getFirstName() + " " + currentUser.getLastName();
        if (!owner.equals(request.getVictimName())) {
            return false;
        }
        String previousStatus = request.getStatus();
        if ("COMPLETED".equalsIgnoreCase(previousStatus) || "CANCELLED".equalsIgnoreCase(previousStatus)) {
            return false;
        }
        request.updateStatus(request.getUrgencyLevel(), "CANCELLED");
        if (!DataWriter.saveRequests(requests.getRequests())) {
            request.updateStatus(request.getUrgencyLevel(), previousStatus);
            return false;
        }
        return true;
    }
    
    // a volunteer picks up an open request that nobody has taken yet
    public boolean acceptRequest(ReliefRequest request) {
        if (!(currentUser instanceof Volunteer) || request == null) {
            return false;
        }
        String previousStatus = request.getStatus();
        if ("COMPLETED".equalsIgnoreCase(previousStatus) || "CANCELLED".equalsIgnoreCase(previousStatus)) {
            return false;
        }
        if (request.getVolunteerId() != null) {
            return false;   // somebody already has it
        }
        request.assignVolunteer(currentUser.getId());
        request.updateStatus(request.getUrgencyLevel(), "ASSIGNED");
        if (!DataWriter.saveRequests(requests.getRequests())) {
            request.assignVolunteer(null);
            request.updateStatus(request.getUrgencyLevel(), previousStatus);
            return false;
        }
        return true;
    }

    // the assigned volunteer marks their own request as completed
    public boolean finishRequest(ReliefRequest request) {
        if (!(currentUser instanceof Volunteer) || request == null) {
            return false;
        }
        if (request.getVolunteerId() == null || !request.getVolunteerId().equals(currentUser.getId())) {
            return false;   // only the volunteer who accepted it can finish it
        }
        String previousStatus = request.getStatus();
        if ("COMPLETED".equalsIgnoreCase(previousStatus) || "CANCELLED".equalsIgnoreCase(previousStatus)) {
            return false;
        }
        request.updateStatus(request.getUrgencyLevel(), "COMPLETED");
        if (!DataWriter.saveRequests(requests.getRequests())) {
            request.updateStatus(request.getUrgencyLevel(), previousStatus);
            return false;
        }
        return true;
    }
}
