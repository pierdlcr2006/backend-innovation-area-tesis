package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

public interface ApplicationDocumentStoragePort {

    byte[] read(java.util.UUID applicationId, String storedName);

    ApplicationDocumentStorageResult store(ApplicationDocumentStorageRequest request);
}
