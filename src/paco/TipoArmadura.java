package paco;

public enum TipoArmadura {

	SINARM(0),
	ARMLIGERA(14),
	ARMMEDIANA(16),
	ARMPESADA(18),
	ESCUDO(2);
	
	private Integer armor;
	
	TipoArmadura (int armor) {
		this.armor = armor;
	}
	
	public int getArmor() {
        return armor;
    }
	
}
