package paco;

public enum TipoClase {
	CLÉRIGO(8),
	PALADIN(10),
	MAGO(6),
	BÁRBARO(12),
	GUERRERO(10),
	MONJE(8),
	PICARO(8),
	BARDO(8),
	BRUJO(8),
	DRUIDA(8),
	HECHICERO(6),
	ARTIFICE(8),
	EXPLORADOR(10);
	
	
	private Integer dadoGolpe;
	
	TipoClase(int dadoGolpe) {
		this.dadoGolpe = dadoGolpe;
	}
	
	public int getDadoDeVida() {
        return dadoGolpe;
    }
	
}
	
		