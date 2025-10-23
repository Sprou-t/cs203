package app.features.tariffs.dto;

import java.util.List;

public class HtsSuggestionResponse {

    private List<HtsSuggestion> suggestions;

    public HtsSuggestionResponse() {}

    public HtsSuggestionResponse(List<HtsSuggestion> suggestions) {
        this.suggestions = suggestions;
    }

    public List<HtsSuggestion> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<HtsSuggestion> suggestions) {
        this.suggestions = suggestions;
    }

    public static class HtsSuggestion {
        private String htsCode;
        private String description;
        private int matchScore;
        private String matchReason;
        private String countryCode;

        public HtsSuggestion() {}

        public HtsSuggestion(String htsCode, String description, int matchScore, String matchReason, String countryCode) {
            this.htsCode = htsCode;
            this.description = description;
            this.matchScore = matchScore;
            this.matchReason = matchReason;
            this.countryCode = countryCode;
        }

        public String getHtsCode() {
            return htsCode;
        }

        public void setHtsCode(String htsCode) {
            this.htsCode = htsCode;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getMatchScore() {
            return matchScore;
        }

        public void setMatchScore(int matchScore) {
            this.matchScore = matchScore;
        }

        public String getMatchReason() {
            return matchReason;
        }

        public void setMatchReason(String matchReason) {
            this.matchReason = matchReason;
        }

        public String getCountryCode() {
            return countryCode;
        }

        public void setCountryCode(String countryCode) {
            this.countryCode = countryCode;
        }
    }
}