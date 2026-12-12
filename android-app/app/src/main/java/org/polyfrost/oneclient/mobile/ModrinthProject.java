package org.polyfrost.oneclient.mobile;

final class ModrinthProject {
    private ModrinthProject() { }

    static String projectUrl(String type, String slug) {
        if (!isLinkable(type, slug)) {
            return null;
        }
        return "https://modrinth.com/" + type + "/" + slug;
    }

    private static boolean isLinkable(String type, String slug) {
        boolean supportedType = "mod".equals(type) || "modpack".equals(type)
                || "resourcepack".equals(type) || "shader".equals(type)
                || "plugin".equals(type) || "datapack".equals(type);
        return supportedType && slug != null && slug.matches("[A-Za-z0-9_-]{1,100}");
    }
}
