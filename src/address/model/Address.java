package address.model;

public record Address(String city, String street, String house, int floor) {

    public Address {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("У адреса должен быть указан город");
        }
        if (street == null || street.isBlank()) {
            throw new IllegalArgumentException("У адреса должна быть указана улица");
        }
        if (house == null || house.isBlank()) {
            throw new IllegalArgumentException("У адреса должен быть указан номер дома");
        }
        if (floor < 1) {
            throw new IllegalArgumentException(
                    "Этажность здания должна быть положительной: " + floor);
        }
    }

    public static Address parse(String city, String street, String house, String floor) {
        try {
            return new Address(city, street, house, Integer.parseInt(floor.strip()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Этажность должна быть целым числом, а не \"" + floor + "\"");
        }
    }

    @Override
    public String toString() {
        return city + ", " + street + ", д. " + house + " (" + floor + " эт.)";
    }
}
