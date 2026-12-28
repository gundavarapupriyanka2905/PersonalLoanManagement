package com.plms.customer.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "customer_profile")
public class CustomerProfile {

	@Id
	@Column(length = 36)
	private String id;

	@Column(name = "user_id", nullable = false, unique = true, length = 36)
	private String userId;

	@Column(name = "full_name", length = 120)
	private String fullName;

	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;

	@Column(length = 20)
	private String phone;

	@Column(length = 255)
	private String address;

	@Column(name = "employment_type", length = 30)
	private String employmentType;

	@Column(name = "monthly_income", precision = 15, scale = 2)
	private BigDecimal monthlyIncome;

	@Column(name = "existing_monthly_obligations", precision = 15, scale = 2)
	private BigDecimal existingMonthlyObligations;

	@Version
	private long version;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();

	protected CustomerProfile() {
	}

	public CustomerProfile(String userId) {
		this.id = UUID.randomUUID().toString();
		this.userId = userId;
		this.createdAt = Instant.now();
		this.updatedAt = Instant.now();
	}

	public String getId() {
		return id;
	}

	public String getUserId() {
		return userId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String v) {
		this.fullName = v;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate v) {
		this.dateOfBirth = v;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String v) {
		this.phone = v;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String v) {
		this.address = v;
	}

	public String getEmploymentType() {
		return employmentType;
	}

	public void setEmploymentType(String v) {
		this.employmentType = v;
	}

	public BigDecimal getMonthlyIncome() {
		return monthlyIncome;
	}

	public void setMonthlyIncome(BigDecimal v) {
		this.monthlyIncome = v;
	}

	public BigDecimal getExistingMonthlyObligations() {
		return existingMonthlyObligations;
	}

	public void setExistingMonthlyObligations(BigDecimal v) {
		this.existingMonthlyObligations = v;
	}

	public long getVersion() {
		return version;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void touch() {
		this.updatedAt = Instant.now();
	}
}
