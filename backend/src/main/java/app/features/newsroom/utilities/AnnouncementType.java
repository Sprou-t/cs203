package app.features.newsroom.utilities;

/**
 * Enum representing the type/category of an announcement.
 * Used for filtering and displaying appropriate icons in the UI.
 */
public enum AnnouncementType {
    /** Tariff rate or policy updates */
    TARIFF_UPDATE,
    
    /** System downtime or maintenance notifications */
    SYSTEM_MAINTENANCE,
    
    /** New features or functionality announcements */
    NEW_FEATURE,
    
    /** Changes to terms, policies, or regulations */
    POLICY_CHANGE,
    
    /** General announcements that don't fit other categories */
    GENERAL
}
