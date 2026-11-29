package com.tecsup.edu.pe.innovationarea.shared.storage;

public interface ObjectStoragePort {

    StoredObject store(StoreObjectRequest request);

    StoredObjectContent read(ReadObjectRequest request);

    PresignedObjectUrl presignRead(PresignReadObjectRequest request);

    void delete(DeleteObjectRequest request);
}
