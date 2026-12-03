package GRADUATION.GP2.Models;

public class RateCommentDto {
    private String comment;
    private Double rate;

    public String getComment() {
        return comment;
    }

    public RateCommentDto(String comment,Double rate) {
        this.comment = comment;
        this.rate=rate;
    }

    public Double getRate() {
        return rate;
    }
}
