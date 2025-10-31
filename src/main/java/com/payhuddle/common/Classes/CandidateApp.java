package com.payhuddle.common.Classes;



import java.util.ArrayList;
import java.util.List;

/**
 * Candidate Applications
 * CandidateApp structure defines the candidate list application format
 */

public class CandidateApp {
    // List to store candidate applications
    public List<CandidateApp> candidateAppList = new ArrayList<>();

    public int getAidLength() {
        return aidLength;
    }

    public void setAidLength(int aidLength) {
        this.aidLength = aidLength;
    }

    public byte[] getAid() {
        return aid;
    }

    public void setAid(byte[] aid) {
        this.aid = aid;
    }

    public byte[] getKernelID() {
        return kernelID;
    }

    public void setKernelID(byte[] kernelID) {
        this.kernelID = kernelID;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    /**
     * Length in bytes, e.g., 8
     */
    public int aidLength;

    /**
     * Application Identifier (AID), e.g., {0xA0, 0x00, 0x00, 0x00, 0x00, 0x10, 0x10}
     */
    public byte[] aid;

    /**
     * Kernel ID (Tag.9F2A)
     */
    public byte[] kernelID;

    /**
     * Application Priority
     */
    public int priority;

    /**
     * Gets the list of candidate applications.
     *
     * @return the list of candidate applications
     */
    public List<CandidateApp> getCandidateAppList() {
        return candidateAppList;
    }

    /**
     * Sets the list of candidate applications.
     *
     * @param candidateAppList the list of candidate applications to set
     */
    public void setCandidateAppList(List<CandidateApp> candidateAppList) {
        this.candidateAppList = candidateAppList;
    }
}
