package com.sbeam.gameserver.entity;


public class HunterProfiles {

  private long id;
  private long playerId;
  private long slotId;
  private String name;
  private long gender;
  private String appearance;
  private long hunterRank;
  private long hunterRankExp;
  private long zenny;
  private long researchPoints;
  private long equippedWeaponId;
  private long equippedHeadId;
  private long equippedChestId;
  private long equippedArmId;
  private long equippedWaistId;
  private long equippedLegId;
  private long equippedCharmId;
  private long totalQuestsCompleted;
  private long totalMonstersHunted;
  private long totalPlaySeconds;
  private java.sql.Timestamp createdAt;
  private java.sql.Timestamp updatedAt;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public long getPlayerId() {
    return playerId;
  }

  public void setPlayerId(long playerId) {
    this.playerId = playerId;
  }


  public long getSlotId() {
    return slotId;
  }

  public void setSlotId(long slotId) {
    this.slotId = slotId;
  }


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public long getGender() {
    return gender;
  }

  public void setGender(long gender) {
    this.gender = gender;
  }


  public String getAppearance() {
    return appearance;
  }

  public void setAppearance(String appearance) {
    this.appearance = appearance;
  }


  public long getHunterRank() {
    return hunterRank;
  }

  public void setHunterRank(long hunterRank) {
    this.hunterRank = hunterRank;
  }


  public long getHunterRankExp() {
    return hunterRankExp;
  }

  public void setHunterRankExp(long hunterRankExp) {
    this.hunterRankExp = hunterRankExp;
  }


  public long getZenny() {
    return zenny;
  }

  public void setZenny(long zenny) {
    this.zenny = zenny;
  }


  public long getResearchPoints() {
    return researchPoints;
  }

  public void setResearchPoints(long researchPoints) {
    this.researchPoints = researchPoints;
  }


  public long getEquippedWeaponId() {
    return equippedWeaponId;
  }

  public void setEquippedWeaponId(long equippedWeaponId) {
    this.equippedWeaponId = equippedWeaponId;
  }


  public long getEquippedHeadId() {
    return equippedHeadId;
  }

  public void setEquippedHeadId(long equippedHeadId) {
    this.equippedHeadId = equippedHeadId;
  }


  public long getEquippedChestId() {
    return equippedChestId;
  }

  public void setEquippedChestId(long equippedChestId) {
    this.equippedChestId = equippedChestId;
  }


  public long getEquippedArmId() {
    return equippedArmId;
  }

  public void setEquippedArmId(long equippedArmId) {
    this.equippedArmId = equippedArmId;
  }


  public long getEquippedWaistId() {
    return equippedWaistId;
  }

  public void setEquippedWaistId(long equippedWaistId) {
    this.equippedWaistId = equippedWaistId;
  }


  public long getEquippedLegId() {
    return equippedLegId;
  }

  public void setEquippedLegId(long equippedLegId) {
    this.equippedLegId = equippedLegId;
  }


  public long getEquippedCharmId() {
    return equippedCharmId;
  }

  public void setEquippedCharmId(long equippedCharmId) {
    this.equippedCharmId = equippedCharmId;
  }


  public long getTotalQuestsCompleted() {
    return totalQuestsCompleted;
  }

  public void setTotalQuestsCompleted(long totalQuestsCompleted) {
    this.totalQuestsCompleted = totalQuestsCompleted;
  }


  public long getTotalMonstersHunted() {
    return totalMonstersHunted;
  }

  public void setTotalMonstersHunted(long totalMonstersHunted) {
    this.totalMonstersHunted = totalMonstersHunted;
  }


  public long getTotalPlaySeconds() {
    return totalPlaySeconds;
  }

  public void setTotalPlaySeconds(long totalPlaySeconds) {
    this.totalPlaySeconds = totalPlaySeconds;
  }


  public java.sql.Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(java.sql.Timestamp createdAt) {
    this.createdAt = createdAt;
  }


  public java.sql.Timestamp getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(java.sql.Timestamp updatedAt) {
    this.updatedAt = updatedAt;
  }

}
