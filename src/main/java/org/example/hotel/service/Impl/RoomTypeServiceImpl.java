package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.RoomTypeDAO;
import org.example.hotel.model.entity.RoomType;
import org.example.hotel.service.RoomTypeService;

import java.util.List;

public class RoomTypeServiceImpl implements RoomTypeService {
    private final RoomTypeDAO dao = new RoomTypeDAO();
    @Override
    public void addRoomType(RoomType rt) {
        if (dao.findByName(rt.getTypeName()) != null)
            throw new IllegalArgumentException("Loại phòng đã tồn tại!");
        dao.save(rt);
    }
    @Override
    public void updateRoomType(RoomType rt) { dao.update(rt); }
    @Override
    public void deleteRoomType(RoomType rt) { dao.delete(rt); }
    @Override
    public List<RoomType> getAll()          { return dao.findAll(); }

    @Override
    public RoomType findById(int id) {
        return dao.findById(id);
    }
}