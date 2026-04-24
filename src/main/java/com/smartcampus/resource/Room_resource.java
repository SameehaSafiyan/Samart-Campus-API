package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Path("/rooms")
public class Room_resource {

    // Static ConcurrentHashMap for thread-safe in-memory storage
    static final ConcurrentHashMap<String, Room> roomStore = new ConcurrentHashMap<>();

    // Static initializer block to seed initial data
    static {
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Lab 1", 30);
        Room r3 = new Room("LEC-201", "Lecture Hall A", 200);

        roomStore.put(r1.getId(), r1);
        roomStore.put(r2.getId(), r2);
        roomStore.put(r3.getId(), r3);
    }

    // return all rooms
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> getAllRooms() {
        return new ArrayList<>(roomStore.values());
    }

    // return a specific room
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = roomStore.get(roomId);
        if (room != null) {
            return Response.ok(room).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).entity("{ \"error\" : \"Room with ID " + roomId + " not found\" }").build();
        }
    }

    // Enable the creation of new rooms
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getName() == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Room id and name are required\"}").build();
        }
        if (roomStore.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT).entity("{\"error\": \"Room with ID " + room.getId() + " already exists \"}").build();
        }
        roomStore.put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    //delete a room only if it has no sensors
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = roomStore.get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\" :  \"Room with ID " + roomId + " not found \"}").build();
        }

        // Business Logic - cannot delete room if it still has sensors
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room " + roomId + " cannot be deleted because it still has " + room.getSensorIds().size() + " sensor(s) assigned to it.");
        }

        roomStore.remove(roomId);
        roomStore.remove(roomId);
        return Response.ok().entity("{\"message\":\" Room " + roomId + " has been successfully deleted \"}").build();
    }
}
