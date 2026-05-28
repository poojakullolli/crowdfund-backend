package crowdfund2.entity;

import jakarta.persistence.*;

@Entity
public class Campaign {

    @Id
    @GeneratedValue
    private Long id;

    private String title;
    private String description;

    private double targetAmount;
    private double collectedAmount = 0;
    private double withdrawnAmount = 0;

    private String status = "OPEN";

    @ManyToOne
    private User owner;
    
    private String imageUrl;
    private String imageName;

    public String getImageName() {
		return imageName;
	}

	public void setImageName(String imageName) {
		this.imageName = imageName;
	}

	public String getPdfName() {
		return pdfName;
	}

	public void setPdfName(String pdfName) {
		this.pdfName = pdfName;
	}
	private String pdfName;
    

    public String getImageUrl() {
    	return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getWithdrawnAmount() {
		return withdrawnAmount;
	}

	public void setWithdrawnAmount(double withdrawnAmount) {
		this.withdrawnAmount = withdrawnAmount;
	}

	// getters & setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(double collectedAmount) { this.collectedAmount = collectedAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}