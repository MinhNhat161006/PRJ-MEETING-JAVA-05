package ra.meetingroom.service.service;

import ra.meetingroom.dao.service.ServiceDAO;
import ra.meetingroom.model.service.Service;
import java.util.List;

public class ServiceService {
    private ServiceDAO serviceDAO = new ServiceDAO();
    public List<Service> getAll() { return serviceDAO.getAll(); }
    public boolean add(Service s) { return serviceDAO.insert(s); }
    public boolean update(Service s) { return serviceDAO.update(s); }
    public boolean delete(int id) { return serviceDAO.delete(id); }
}