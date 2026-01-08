module com.udacity.catpoint.imageservice {

    requires java.desktop;

    // ❌ DO NOT require aws / slf4j
    // AwsImageService is excluded from compilation

    exports com.udacity.catpoint.service;
}
