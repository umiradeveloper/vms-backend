package org.sim.umira.resources;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.sim.umira.entities.VmsVendorDetailEntity;
import org.sim.umira.entities.VmsVendorEntity;
import org.sim.umira.handlers.ResponseHandler;

import io.quarkus.security.UnauthorizedException;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/public")
public class PublicRes {

    @Inject
    @ConfigProperty(name = "key.erp")
    String key_erp;
    


    @GET
    @Path("/dokumen-file-public")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces("application/pdf")
    @PermitAll
    public Response getFilePublic(
        @QueryParam("id") String id
    ){
        VmsVendorDetailEntity vme = VmsVendorDetailEntity.findById(id);
        System.out.println(vme.url_dokumen);
        try {
            // String url = "uploads/"+vme.url_dokumen;
            InputStream imageStream = Files.newInputStream(Paths.get(vme.url_dokumen));
            return Response.ok(imageStream).header("Content-Disposition", "inline; filename=\"dokumen.pdf\"").build();
        } catch (Exception e) {
           throw new InternalError("Cant get file");
        }
        
    }

    public record fieldVendorResponse(String vendor_code, String nama_perusahaan, String npwp, String phone, String payment_term, String category, String email){}

    @GET
    @Path("/vendor-all")
    public Response getVendorAll(
        @QueryParam("key") String key
    ){

        if (key == null || key.isBlank()) {
            throw new UnauthorizedException("Key harus di isi");
        }
        if(key.equals("")){
            throw new UnauthorizedException("Key harus di isi");
        }
        if (key == null || key_erp == null ||
            !key.trim().equalsIgnoreCase(key_erp.trim())) {
            throw new UnauthorizedException("Key tidak sesuai");
        }
        try {
            List<fieldVendorResponse> vendorResponse = new ArrayList<>();
            List<VmsVendorEntity> vv = VmsVendorEntity.find(
                "id IN (" +
                        "SELECT MAX(id) FROM VmsVendorEntity " +
                        "WHERE isApproval = ?1 " +
                        "GROUP BY nama_perusahaan" +
                        ") ORDER BY tanggal_pengajuan DESC",
                1).list();

            for(VmsVendorEntity ven: vv){
                String id_vendor = ven.id_vendor.substring(ven.id_vendor.length() - 5);
                vendorResponse.add(new fieldVendorResponse(id_vendor, ven.nama_perusahaan, ven.no_skt, ven.no_hp_pic, "top", ven.kategori+" ("+ven.spesialisasi+")", ven.email_pic));
            }
             return Response.ok().entity(ResponseHandler.ok("Vendor All", vendorResponse)).build();
        } catch (Exception e) {
           throw new InternalError("Cant get vendor");
        }
    }

}
