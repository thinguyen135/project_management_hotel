package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.RoomDAO;
import org.example.hotel.model.dao.RoomTypeDAO;
import org.example.hotel.model.entity.*;
import org.example.hotel.service.RoomService;
import java.util.List;
import java.util.stream.Collectors;

public class RoomServiceImpl implements RoomService {
    private final RoomDAO     roomDAO     = new RoomDAO();
    private final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();

    @Override public void addRoom(Room room) {
        if (roomDAO.findByNumber(room.getRoomNumber()) != null)
            throw new IllegalArgumentException("Số phòng đã tồn tại!");
        roomDAO.save(room);
    }
    @Override public void updateRoom(Room r)               { roomDAO.update(r); }
    @Override public void deleteRoom(Room r)               { roomDAO.delete(r); }
    @Override public List<Room> getAllRooms()               { return roomDAO.findAll(); }
    @Override public List<Room> getAvailableRooms()        { return roomDAO.findAvailableRooms(); }
    @Override public List<RoomType> getAllRoomTypes()       { return roomTypeDAO.findAll(); }
    @Override public void updateRoomStatus(Room r, Room.RoomStatus s) { r.setStatus(s); roomDAO.update(r); }
    @Override public RoomDAO getRoomDAO()                   { return roomDAO; }

    @Override public List<Room> searchByNumber(String kw)  { return roomDAO.searchByNumber(kw); }
    @Override public List<Room> searchByType(String typeName) {
        return roomDAO.findAll().stream()
                .filter(r -> r.getRoomType().getTypeName().toLowerCase().contains(typeName.toLowerCase()))
                .collect(Collectors.toList());
    }
}