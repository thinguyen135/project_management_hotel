package org.example.hotel.controller;

import org.example.hotel.model.entity.*;
import org.example.hotel.service.RoomService;
import org.example.hotel.service.Impl.RoomServiceImpl;
import java.util.List;

public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) { this.service = service; }
    public RoomController() { this.service = new RoomServiceImpl(); }

    public void addRoom(Room r)          { service.addRoom(r); }
    public void updateRoom(Room r)       { service.updateRoom(r); }
    public void deleteRoom(Room r)       { service.deleteRoom(r); }
    public List<Room> getAllRooms()       { return service.getAllRooms(); }
    public List<Room> getAvailableRooms(){ return service.getAvailableRooms(); }
    public List<RoomType> getAllRoomTypes(){ return service.getAllRoomTypes(); }
    public Room findById(int id)         { return service.getRoomDAO().findById(id); }
    public void updateStatus(Room r, Room.RoomStatus s) { service.updateRoomStatus(r, s); }

    public List<Room> searchByNumber(String kw)   { return service.searchByNumber(kw); }
    public List<Room> searchByType(String type)    { return service.searchByType(type); }
}