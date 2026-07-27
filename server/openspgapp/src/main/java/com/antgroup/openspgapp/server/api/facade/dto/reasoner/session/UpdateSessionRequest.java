package com.antgroup.openspgapp.server.api.facade.dto.reasoner.session;

public class UpdateSessionRequest extends CreateSessionRequest {
  private static final long serialVersionUID = 2721946536933394886L;
  private Long id;

  public UpdateSessionRequest(Long appId, String userNo, String name, String description) {
    super(appId, userNo, name, description);
  }

  public UpdateSessionRequest(Long id, Long appId, String userNo, String name, String description) {
    super(appId, userNo, name, description);
    this.id = id;
  }

  public Long getId() {
    return this.id;
  }

  public void setId(Long id) {
    this.id = id;
  }
}
