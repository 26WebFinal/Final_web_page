package edu.handong.sugang.dto;

import java.util.List;

public record MyRegisterDto(List<RegisterDto> list, int totalCredit, boolean confirmed) {
}
