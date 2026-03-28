package org.example.hotel.service;

import org.example.hotel.model.entity.RoomType;
import java.util.List;

public interface RoomTypeService {
    void addRoomType(RoomType rt);

    void updateRoomType(RoomType rt);

    void deleteRoomType(RoomType rt);

    List<RoomType> getAll();

    RoomType findById(int id);
}