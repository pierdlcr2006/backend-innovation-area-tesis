package com.tecsup.edu.pe.innovationarea.shared.storage;

public interface ObjectStoragePort {

    StoredObject store(StoreObjectRequest request);

    StoredObjectContent read(ReadObjectRequest request);

    void delete(DeleteObjectRequest request);
}
