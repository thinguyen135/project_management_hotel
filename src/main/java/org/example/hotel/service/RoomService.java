package org.example.hotel.service;

import org.example.hotel.model.dao.RoomDAO;
import org.example.hotel.model.entity.*;
import java.util.List;

public interface RoomService {
    void addRoom(Room room);
    void updateRoom(Room room);
    void deleteRoom(Room room);
    List<Room> getAllRooms();
    List<Room> getAvailableRooms();
    List<RoomType> getAllRoomTypes();
    void updateRoomStatus(Room room, Room.RoomStatus status);
    RoomDAO getRoomDAO();

    List<Room> searchByNumber(String keyword);
    List<Room> searchByType(String typeName);
}